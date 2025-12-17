package com.shenkong.service.impl;

import com.shenkong.util.DistanceAndTime;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.OrderUserDao;
import com.shenkong.dto.OrderCreateDTO;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.entity.Order;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.service.OrderUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderUserServiceImpl implements OrderUserService {

    @Resource
    private OrderUserDao orderUserDao;

    // 注入百度地图工具类
    @Resource
    private DistanceAndTime distanceAndTime;

    /**
     * 核心：计算timeRange（sendTime值）和骑行距离
     * @param pickAddress 取件地址
     * @param receiveAddress 收件地址
     * @param orderTime 下单时间
     * @return Map：key=timeRange（时间范围）、distance（骑行距离）、isValid（是否有效）
     * 新增：判定跨城市/0米距离等异常场景，避免返回无效数据
     */
    private Map<String, Object> calculateTimeRangeAndDistance(String pickAddress, String receiveAddress, LocalDateTime orderTime) {
        Map<String, Object> resultMap = new HashMap<>();
        // 兜底值（默认+30分钟，距离空）
        String defaultTimeRange = getDefaultTimeRange(orderTime);
        resultMap.put("timeRange", defaultTimeRange);
        resultMap.put("distance", "");
        resultMap.put("isValid", true); // 标记是否为有效路线
        resultMap.put("errorMsg", "");  // 异常提示信息

        // 地址/时间为空，直接返回兜底值（标记为无效）
        if (!StringUtils.hasText(pickAddress) || !StringUtils.hasText(receiveAddress) || orderTime == null) {
            resultMap.put("isValid", false);
            resultMap.put("errorMsg", "取件/收件地址不能为空");
            return resultMap;
        }

        try {
            // 1. 调用百度地图工具类，获取骑行时间和距离
            Map<String, String> baiduResult = distanceAndTime.generateOrderId(pickAddress, receiveAddress);
            String totalDurationStr = baiduResult.get("totalDuration"); // 格式："XXX秒"
            String totalDistanceStr = baiduResult.get("totalDistance"); // 格式："XXX米"

            // 2. 判定异常场景：跨城市/距离0米/时间无效
            boolean isCrossCity = isCrossCity(pickAddress, receiveAddress); // 跨城市判定
            boolean isDistanceInvalid = "0米".equals(totalDistanceStr) || totalDistanceStr == null; // 距离无效
            boolean isDurationInvalid = totalDurationStr == null || !totalDurationStr.endsWith("秒") || "0秒".equals(totalDurationStr); // 时间无效

            if (isCrossCity) {
                // 跨城市直接标记无效
                resultMap.put("isValid", false);
                resultMap.put("errorMsg", "暂不支持跨城市配送路线计算");
                return resultMap;
            }
            if (isDistanceInvalid || isDurationInvalid) {
                // 距离/时间无效标记
                resultMap.put("isValid", false);
                resultMap.put("errorMsg", "地址无法解析/距离过近，无法计算有效配送路线");
                return resultMap;
            }

            // 3. 处理距离（直接返回百度结果）
            resultMap.put("distance", totalDistanceStr);

            // 4. 处理时间范围（骑行时间+5分钟）
            int totalDuration = Integer.parseInt(totalDurationStr.replace("秒", ""));
            int rideMinute = totalDuration / 60; // 秒转分钟（取整）
            // 额外判定：骑行时间过短（<1分钟）也标记无效
            if (rideMinute <= 0) {
                resultMap.put("isValid", false);
                resultMap.put("errorMsg", "配送地址距离过近，无法计算有效配送时间");
                return resultMap;
            }
            int finalDeliverMinute = rideMinute + 5; // 骑行时间+5分钟冗余

            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            String orderTimePart = orderTime.format(timeFormatter);
            LocalDateTime finalTime = orderTime.plusMinutes(finalDeliverMinute);
            String finalTimePart = finalTime.format(timeFormatter);
            resultMap.put("timeRange", orderTimePart + "-" + finalTimePart);
        } catch (Exception e) {
            e.printStackTrace(); // 异常时保留兜底值
            resultMap.put("isValid", false);
            resultMap.put("errorMsg", "路线计算失败：" + e.getMessage());
        }
        return resultMap;
    }

    /**
     * 兜底方法：返回固定+30分钟的时间范围
     */
    private String getDefaultTimeRange(LocalDateTime orderTime) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm:ss");
        String start = orderTime.format(fmt);
        String end = orderTime.plusMinutes(30).format(fmt);
        return start + "-" + end;
    }

    /**
     * 简易判定是否跨城市（纯字符串解析，不依赖第三方API/工具类）
     * @param addr1 取件地址
     * @param addr2 收件地址
     * @return true=跨城市，false=同城市
     */
    private boolean isCrossCity(String addr1, String addr2) {
        if (!StringUtils.hasText(addr1) || !StringUtils.hasText(addr2)) {
            return false;
        }
        // 提取城市关键词（匹配XX市/直辖市）
        String city1 = extractCityFromAddress(addr1);
        String city2 = extractCityFromAddress(addr2);
        // 城市为空/不一致则判定为跨城市
        return !StringUtils.hasText(city1) || !StringUtils.hasText(city2) || !city1.equals(city2);
    }

    /**
     * 从地址中提取城市名称（简易版）
     * @param addr 地址字符串
     * @return 城市名称（如"石家庄市"、"北京市"）
     */
    private String extractCityFromAddress(String addr) {
        // 匹配直辖市（北京/上海/天津/重庆）
        if (addr.contains("北京")) return "北京";
        if (addr.contains("上海")) return "上海";
        if (addr.contains("天津")) return "天津";
        if (addr.contains("重庆")) return "重庆";
        // 匹配XX市格式（如石家庄市、郑州市）
        int cityIndex = addr.indexOf("市");
        if (cityIndex > 0) {
            // 向前截取2-4个字符（匹配"石家庄市"等）
            int startIndex = Math.max(0, cityIndex - 3);
            return addr.substring(startIndex, cityIndex + 1);
        }
        return "";
    }

    /**
     * 查询用户默认地址
     */
    @Override
    public Result<Object> getDefaultAddressByOutUserId(Integer outUserId) {
        try {
            if (outUserId == null) {
                return Result.error("用户ID不能为空");
            }
            Integer exists = orderUserDao.checkOutUserIdExists(outUserId);
            if (exists == null || exists == 0) {
                return Result.error("用户ID（outUserId=" + outUserId + "）不存在");
            }
            List<OrderUserDTO> data = orderUserDao.selectDefaultAddressByOutUserId(outUserId);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询默认地址失败：" + e.getMessage());
        }
    }

    /**
     * 分页查询用户地址（纯XML实现）
     */
    @Override
    public Result<IPage<OrderUserDTO>> getAddressByOutUserIdWithPage(Integer outUserId, Integer pageNum, Integer pageSize) {
        try {
            if (outUserId == null) {
                return Result.error("用户ID不能为空");
            }
            Integer exists = orderUserDao.checkOutUserIdExists(outUserId);
            if (exists == null || exists == 0) {
                return Result.error("用户ID（outUserId=" + outUserId + "）不存在");
            }
            pageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
            pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

            IPage<OrderUserDTO> page = new Page<>(pageNum, pageSize);
            IPage<OrderUserDTO> resultPage = orderUserDao.selectAddressByOutUserIdWithPage(page, outUserId);
            return Result.success(resultPage);
        } catch (Exception e) {
            return Result.error("分页查询地址失败：" + e.getMessage());
        }
    }

    /**
     * 处理发货信息（纯XML实现，返回outUserAddressId）
     */
    @Override
    public Result<OrderUserDTO> handleDeliveryInfo(Map<String, Object> paramMap) {
        try {
            // 1. 提取参数
            Integer outUserId = (Integer) paramMap.get("outUserId");
            String contactName = (String) paramMap.get("contactName");
            String contactTel = (String) paramMap.get("contactTel");
            String contactAddress = (String) paramMap.get("contactAddress");
            Integer isSave = (Integer) paramMap.get("isSave");

            // 2. 参数校验
            if (outUserId == null) return Result.error("用户ID不能为空");
            if (!StringUtils.hasText(contactName)) return Result.error("联系人姓名不能为空");
            if (!StringUtils.hasText(contactTel)) return Result.error("联系人手机号不能为空");
            if (!StringUtils.hasText(contactAddress)) return Result.error("联系人地址不能为空");

            // 3. 校验用户存在
            Integer exists = orderUserDao.checkOutUserIdExists(outUserId);
            if (exists == null || exists == 0) {
                return Result.error("用户ID（outUserId=" + outUserId + "）不存在");
            }

            // 4. 手机号脱敏
            String desensitizedTel = contactTel.length() >= 7
                    ? contactTel.substring(0, 3) + "****" + contactTel.substring(contactTel.length() - 4)
                    : contactTel;

            // 5. 构造返回DTO
            OrderUserDTO resultDTO = new OrderUserDTO();
            resultDTO.setContactName(contactName);
            resultDTO.setDesensitizedTel(desensitizedTel);
            resultDTO.setContactAddress(contactAddress);
            resultDTO.setOutUserAddressId(null); // 未插入则为null

            // 6. 勾选存入地址簿则入库（修复ID类型转换）
            if (isSave != null && isSave == 1) {
                Map<String, Object> insertParam = new HashMap<>();
                insertParam.put("outUserId", outUserId);
                insertParam.put("contactName", contactName);
                insertParam.put("contactTel", contactTel);
                insertParam.put("contactAddress", contactAddress);

                // 执行插入（XML实现自增ID回写）
                orderUserDao.insertOutUserAddress(insertParam);

                // 核心修复：先转为BigInteger，再转Integer（解决类型转换异常）
                Object idObj = insertParam.get("outUserAddressId");
                Integer addressId = null;
                if (idObj != null) {
                    if (idObj instanceof BigInteger) {
                        addressId = ((BigInteger) idObj).intValue(); // BigInteger转Integer
                    } else if (idObj instanceof Integer) {
                        addressId = (Integer) idObj; // 兼容Integer类型
                    }
                }

                // 校验插入结果
                if (addressId == null || addressId <= 0) {
                    return Result.error("地址存入地址簿失败");
                }
                resultDTO.setOutUserAddressId(addressId);
            }

            // 7. 返回结果
            return Result.success(resultDTO);
        } catch (Exception e) {
            return Result.error("处理发货信息失败：" + e.getMessage());
        }
    }

    /**
     * 编辑地址核心逻辑
     */
    @Override
    public Result<IPage<OrderUserDTO>> editAddress(Map<String, Object> paramMap) {
        try {
            // 1. 提取请求参数
            Integer outUserAddressId = (Integer) paramMap.get("outUserAddressId");
            String contactAddress = (String) paramMap.get("contactAddress");
            String doorNumber = (String) paramMap.get("doorNumber");
            String contactName = (String) paramMap.get("contactName");
            String contactTel = (String) paramMap.get("contactTel");
            Integer isSave = (Integer) paramMap.get("isSave");
            Integer pageNum = (Integer) paramMap.get("pageNum");
            Integer pageSize = (Integer) paramMap.get("pageSize");

            // 2. 校验必填参数
            if (outUserAddressId == null) {
                return Result.error("地址ID（outUserAddressId）不能为空");
            }
            if (isSave == null) {
                return Result.error("是否存入地址簿（isSave）不能为空");
            }

            // 3. 校验地址ID是否存在 + 查询原始地址详情
            OrderUserAddress originalAddress = orderUserDao.selectAddressDetailById(outUserAddressId);
            if (originalAddress == null) {
                return Result.error("地址ID（outUserAddressId=" + outUserAddressId + "）不存在");
            }
            Integer outUserId = originalAddress.getOutUserId();

            // 4. 内存中合并修改字段（不管isSave是否为1，先合并）
            OrderUserAddress modifiedAddress = new OrderUserAddress();
            // 复制原始字段
            BeanUtils.copyProperties(originalAddress, modifiedAddress);
            // 覆盖前端传递的修改字段（传哪个改哪个）
            if (StringUtils.hasText(contactAddress)) {
                modifiedAddress.setContactAddress(contactAddress);
            }
            if (StringUtils.hasText(doorNumber)) {
                modifiedAddress.setDoorNumber(doorNumber);
            }
            if (StringUtils.hasText(contactName)) {
                modifiedAddress.setContactName(contactName);
            }
            if (StringUtils.hasText(contactTel)) {
                modifiedAddress.setContactTel(contactTel);
            }

            // 5. 勾选存入地址簿（isSave=1）则执行数据库修改
            if (isSave == 1) {
                Map<String, Object> updateParam = new HashMap<>();
                updateParam.put("outUserAddressId", outUserAddressId);
                if (StringUtils.hasText(contactAddress)) updateParam.put("contactAddress", contactAddress);
                if (StringUtils.hasText(doorNumber)) updateParam.put("doorNumber", doorNumber);
                if (StringUtils.hasText(contactName)) updateParam.put("contactName", contactName);
                if (StringUtils.hasText(contactTel)) updateParam.put("contactTel", contactTel);

                int updateCount = orderUserDao.updateAddress(updateParam);
                if (updateCount <= 0) {
                    return Result.error("地址修改失败，请重试");
                }
            }

            // 6. 分页查询该用户的全部地址（数据库原始数据）
            pageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
            pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;
            IPage<OrderUserDTO> page = new Page<>(pageNum, pageSize);
            IPage<OrderUserDTO> pageResult = orderUserDao.selectAddressByOutUserIdWithPage(page, outUserId);

            // 7. 替换分页列表中对应地址ID的数据为「合并后」的修改数据
            List<OrderUserDTO> finalRecords = pageResult.getRecords().stream().map(dto -> {
                if (dto.getOutUserAddressId().equals(outUserAddressId)) {
                    // 重新构造DTO：使用合并后的字段 + 脱敏手机号 + 拼接地址
                    OrderUserDTO newDto = new OrderUserDTO();
                    newDto.setOutUserAddressId(modifiedAddress.getOutUserAddressId());
                    newDto.setContactName(modifiedAddress.getContactName());
                    // 手机号脱敏
                    String desensitizedTel = modifiedAddress.getContactTel().length() >= 7
                            ? modifiedAddress.getContactTel().substring(0, 3) + "****" + modifiedAddress.getContactTel().substring(modifiedAddress.getContactTel().length() - 4)
                            : modifiedAddress.getContactTel();
                    newDto.setDesensitizedTel(desensitizedTel);
                    // 拼接地址+门牌号
                    newDto.setContactAddress(String.join("-",
                            Optional.ofNullable(modifiedAddress.getContactAddress()).orElse(""),
                            Optional.ofNullable(modifiedAddress.getDoorNumber()).orElse("")
                    ).replaceAll("^-|-$", "")); // 去除首尾多余的-
                    return newDto;
                }
                return dto;
            }).collect(Collectors.toList());
            pageResult.setRecords(finalRecords);

            // 8. 返回结果
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error("编辑地址失败：" + e.getMessage());
        }
    }

    /**
     * 删除地址
     */
    @Override
    public Result<Object> deleteAddress(Map<String, Object> paramMap) {
        try {
            // 1. 提取参数
            Integer outUserAddressId = (Integer) paramMap.get("outUserAddressId");

            // 2. 校验必填参数
            if (outUserAddressId == null) {
                return Result.error("地址ID（outUserAddressId）不能为空");
            }

            // 3. 校验地址是否存在（未删除状态）
            Integer addressExists = orderUserDao.selectCountByAddressId(outUserAddressId);
            if (addressExists == null || addressExists == 0) {
                return Result.error("地址ID（outUserAddressId=" + outUserAddressId + "）不存在或已删除");
            }

            // 4. 执行逻辑删除（更新delflag='1'）
            int deleteCount = orderUserDao.deleteAddressById(outUserAddressId);
            if (deleteCount <= 0) {
                return Result.error("地址删除失败，请重试");
            }

            // 5. 返回成功结果
            return Result.success("地址删除成功");
        } catch (Exception e) {
            return Result.error("删除地址失败：" + e.getMessage());
        }
    }

    /**
     * 创建订单核心逻辑（事务控制，保证两表插入原子性）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<OrderCreateVO> createOrder(OrderCreateDTO dto) {
        try {
            // 1. 参数校验
            if (dto.getOutUserId() == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }
            if (!StringUtils.hasText(dto.getPickName())) {
                return Result.error("取件人姓名（pickName）不能为空");
            }
            if (!StringUtils.hasText(dto.getPickAddress())) {
                return Result.error("取件地址（pickAddress）不能为空");
            }
            if (!StringUtils.hasText(dto.getPickTel())) {
                return Result.error("取件人电话（pickTel）不能为空");
            }
            if (!StringUtils.hasText(dto.getReceiveName())) {
                return Result.error("收件人姓名（receiveName）不能为空");
            }
            if (!StringUtils.hasText(dto.getReceiveAddress())) {
                return Result.error("收件地址（receiveAddress）不能为空");
            }
            if (!StringUtils.hasText(dto.getReceiveTel())) {
                return Result.error("收件人电话（receiveTel）不能为空");
            }
            if (!StringUtils.hasText(dto.getServiceName())) {
                return Result.error("订单名称（serviceName）不能为空");
            }
            if (dto.getPaymentAmount() == null || dto.getPaymentAmount().compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("付款金额（paymentAmount）必须大于0");
            }
            if (dto.getOrderDetailsType() == null || (dto.getOrderDetailsType() != 0 && dto.getOrderDetailsType() != 1)) {
                return Result.error("订单类型（orderDetailsType）必须为0（帮我送）或1（帮我取）");
            }
            if (!StringUtils.hasText(dto.getIsSetVolume())) {
                return Result.error("是否设置体积（isSetVolume）不能为空");
            }
            // isSetVolume=1时校验长宽高
            if ("1".equals(dto.getIsSetVolume())) {
                if (dto.getDlength() == null || dto.getDlength().compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error("设置体积时，长度（dlength）必须大于0");
                }
                if (dto.getWidth() == null || dto.getWidth().compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error("设置体积时，宽度（width）必须大于0");
                }
                if (dto.getHeight() == null || dto.getHeight().compareTo(BigDecimal.ZERO) <= 0) {
                    return Result.error("设置体积时，高度（height）必须大于0");
                }
            }

            // 2. 生成订单编号（ORDER+yyyyMMddHHmmss+6位随机数）
            String orderNum = generateOrderNum();

            // 3. 计算分佣
            // 3.1 查询跑腿类分佣比例
            BigDecimal runRate = orderUserDao.selectCommissionRateByName("跑腿类");
            if (runRate == null) {
                return Result.error("未配置跑腿类分佣比例");
            }
            // 3.2 查询代寄/代取分佣比例
            String commissionName = dto.getOrderDetailsType() == 0 ? "代寄快递" : "代取快递";
            BigDecimal typeRate = orderUserDao.selectCommissionRateByName(commissionName);
            if (typeRate == null) {
                return Result.error("未配置" + commissionName + "分佣比例");
            }
            // 3.3 计算服务者收益 = 付款金额 × 跑腿类比例 × 代寄/代取比例
            BigDecimal serviceProfit = dto.getPaymentAmount().multiply(runRate).multiply(typeRate).setScale(2, BigDecimal.ROUND_HALF_UP);
            // 3.4 查询合伙人费率
            BigDecimal partnerRate = orderUserDao.selectPartnerRate();
            if (partnerRate == null) {
                return Result.error("未配置合伙人费率");
            }
            // 3.5 计算合伙人收益 = 付款金额 × 合伙人费率
            BigDecimal partnerProfit = dto.getPaymentAmount().multiply(partnerRate).setScale(2, BigDecimal.ROUND_HALF_UP);
            // 3.6 计算平台收益 = 付款金额 - 服务者收益 - 合伙人收益
            BigDecimal platformProfit = dto.getPaymentAmount().subtract(serviceProfit).subtract(partnerProfit).setScale(2, BigDecimal.ROUND_HALF_UP);

            // 4. 组装t_order数据
            Order order = new Order();
            order.setOrderNum(orderNum);
            order.setOrderTime(LocalDateTime.now()); // 下单时间（当前时间）
            order.setPaymentAmount(dto.getPaymentAmount());
            order.setAddress(dto.getOrderDetailsType() == 0 ? dto.getPickAddress() : dto.getReceiveAddress());
            order.setOrderStatus("1"); // 默认订单状态1
            order.setServiceProfit(serviceProfit);
            order.setPartnerProfit(partnerProfit);
            order.setPlatformProfit(platformProfit);
            order.setMerchantProfit(null); // 商家收益null
            order.setServiceStaffName(null); // 服务人员姓名null
            order.setOutUserName(dto.getOrderDetailsType() == 0 ? dto.getPickName() : dto.getReceiveName());
            order.setServiceName(dto.getServiceName());
            order.setMerchantName(null); // 商家姓名null
            order.setDelflag("0"); // 未删除
            order.setMerchantId(null); // 商家IDnull
            order.setServiceStaffId(null); // 服务人员IDnull
            order.setOutUserId(dto.getOutUserId());
            // 5. 插入t_order，获取自增orderId
            orderUserDao.insertOrder(order);
            Integer orderId = order.getOrderId();
            if (orderId == null || orderId <= 0) {
                return Result.error("订单插入失败");
            }

            // 6. 组装t_order_details数据，插入表
            Map<String, Object> detailParam = new HashMap<>();
            detailParam.put("orderId", orderId);
            detailParam.put("pickName", dto.getPickName());
            detailParam.put("pickAddress", dto.getPickAddress());
            detailParam.put("pickTel", dto.getPickTel());
            detailParam.put("receiveName", dto.getReceiveName());
            detailParam.put("receiveAddress", dto.getReceiveAddress());
            detailParam.put("receiveTel", dto.getReceiveTel());
            detailParam.put("serviceStaffTel", null); // 服务人员电话null
            detailParam.put("payWay", "在线支付"); // 固定在线支付
            detailParam.put("orderDetailsType", dto.getOrderDetailsType());
            detailParam.put("weight", dto.getWeight());
            detailParam.put("dlength", dto.getIsSetVolume().equals("1") ? dto.getDlength() : null);
            detailParam.put("width", dto.getIsSetVolume().equals("1") ? dto.getWidth() : null);
            detailParam.put("height", dto.getIsSetVolume().equals("1") ? dto.getHeight() : null);
            detailParam.put("isSetVolume", dto.getIsSetVolume());
            orderUserDao.insertOrderDetails(detailParam);

            // 7. 计算timeRange和distance（新增：判定是否有效）
            Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                    dto.getPickAddress(),
                    dto.getReceiveAddress(),
                    order.getOrderTime()
            );
            // 判定路线是否有效，无效则回滚事务并返回错误
            boolean isValid = (boolean) timeDistanceMap.get("isValid");
            if (!isValid) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly(); // 事务回滚
                return Result.error((String) timeDistanceMap.get("errorMsg"));
            }

            // 8. 组装返回VO
            OrderCreateVO vo = new OrderCreateVO();
            BeanUtils.copyProperties(dto, vo);
            vo.setOrderId(orderId);
            vo.setOrderNum(orderNum);
            vo.setOrderTime(order.getOrderTime());
            vo.setPayWay("在线支付");
            vo.setPaymentAmount(dto.getPaymentAmount());
            vo.setServiceStaffName(null);
            vo.setServiceStaffTel(null);
            // 赋值sendTime（timeRange）和distance
            // 直接给String类型的sendTime赋值（调用lombok生成的setSendTime(String)）
            vo.setSendTime((String) timeDistanceMap.get("timeRange"));
            // 若需要兜底逻辑（当timeRange为空时），调用重命名后的方法
            if (StringUtils.isEmpty(vo.getSendTime())) {
                vo.generateDefaultSendTime(order.getOrderTime());
            }
            vo.setDistance((String) timeDistanceMap.get("distance"));

            // 9. 返回成功结果
            return Result.success(vo);
        } catch (Exception e) {
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 生成订单编号：ORDER+yyyyMMddHHmmss+6位随机数
     */
    private String generateOrderNum() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timeStr = LocalDateTime.now().format(formatter);
        Random random = new Random();
        int randomNum = random.nextInt(900000) + 100000; // 6位随机数
        return "ORDER" + timeStr + randomNum;
    }

    /**
     * 查询用户的全部服务人员订单（分组返回帮我送/帮我取）
     */
    @Override
    public Result<Map<String, Object>> getStaffOrderByOutUserId(Map<String, Object> paramMap) {
        try {
            // 1. 解析参数
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            // 2. 参数校验
            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            // 3. 分页查询订单
            IPage<OrderStaffVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderStaffVO> orderPage = orderUserDao.selectStaffOrderByOutUserId(page, outUserId);
            List<OrderStaffVO> orderList = orderPage.getRecords();

            // 4. 处理字段格式化
            orderList.forEach(vo -> {
                vo.setOrderTimeStr();          // 格式化订单时间
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述
                vo.generateSendTime();         // 兜底生成sendTime（实际会被覆盖）
            });

            // 5. 构造分页Map
            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);    // 订单列表（第一）
            pageResult.put("total", orderPage.getTotal());  // 总条数（第二）
            pageResult.put("current", orderPage.getCurrent()); // 当前页（第三）
            pageResult.put("pages", orderPage.getPages());   // 总页数（第四）
            pageResult.put("size", orderPage.getSize());     // 每页条数（第五）

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询服务人员订单失败：" + e.getMessage());
        }
    }

    /**
     * 根据orderId查询订单详情
     */
    @Override
    public Result<OrderDetailVO> getOrderDetailByOrderId(Integer orderId) {
        try {
            // 1. 参数校验
            if (orderId == null) {
                return Result.error("订单ID（orderId）不能为空");
            }

            // 2. 查询订单详情
            OrderDetailVO orderDetail = orderUserDao.selectOrderDetailByOrderId(orderId);
            if (orderDetail == null) {
                return Result.error("未查询到该订单（orderId=" + orderId + "）");
            }

            // 3. 计算timeRange和distance并赋值（新增：判定是否有效）
            Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                    orderDetail.getPickAddress(),
                    orderDetail.getReceiveAddress(),
                    orderDetail.getOrderTime()
            );
            boolean isValid = (boolean) timeDistanceMap.get("isValid");
            if (!isValid) {
                // 无效路线直接返回错误提示
                return Result.error((String) timeDistanceMap.get("errorMsg"));
            }
            orderDetail.setSendTime((String) timeDistanceMap.get("timeRange"));
            orderDetail.setDistance((String) timeDistanceMap.get("distance"));

            return Result.success(orderDetail);
        } catch (Exception e) {
            return Result.error("查询订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 更新订单状态为2，并查询详情
     */
    @Override
    public Result<OrderDetailVO> updateStatusTo2AndQuery(Integer orderId) {
        try {
            // 1. 参数校验
            if (orderId == null) {
                return Result.error("订单ID（orderId）不能为空");
            }

            // 2. 更新订单状态：1→2
            int updateCount = orderUserDao.updateOrderStatusTo2(orderId);
            if (updateCount == 0) {
                return Result.error("更新失败！订单不存在/状态非1/已删除");
            }

            // 3. 查询更新后的订单详情
            OrderDetailVO orderDetail = orderUserDao.selectOrderDetailWithStatusName(orderId);
            if (orderDetail == null) {
                return Result.error("更新成功，但未查询到订单详情");
            }

            // 4. 计算timeRange和distance并赋值（新增：判定是否有效）
            Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                    orderDetail.getPickAddress(),
                    orderDetail.getReceiveAddress(),
                    orderDetail.getOrderTime()
            );
            boolean isValid = (boolean) timeDistanceMap.get("isValid");
            if (!isValid) {
                return Result.error((String) timeDistanceMap.get("errorMsg"));
            }
            orderDetail.setSendTime((String) timeDistanceMap.get("timeRange"));
            orderDetail.setDistance((String) timeDistanceMap.get("distance"));

            return Result.success(orderDetail);
        } catch (Exception e) {
            return Result.error("更新并查询订单失败：" + e.getMessage());
        }
    }

    /**
     * 查询待支付的订单
     */
    @Override
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus1(Map<String, Object> paramMap) {
        try {
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            //分页查询订单
            IPage<OrderListByOutUserIdVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderListByOutUserIdVO> orderPage = orderUserDao.selectOrderListByOutUserIdAndStatus1(page, outUserId);
            List<OrderListByOutUserIdVO> orderList = orderPage.getRecords();

            //处理字段格式化（新增：无效路线标记提示）
            orderList.forEach(vo -> {
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述
                // 计算timeRange和distance并赋值
                Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                        vo.getPickAddress(),
                        vo.getReceiveAddress(),
                        vo.getOrderTime()
                );
                boolean isValid = (boolean) timeDistanceMap.get("isValid");
                if (isValid) {
                    vo.setSendTime((String) timeDistanceMap.get("timeRange"));
                    vo.setDistance((String) timeDistanceMap.get("distance"));
                } else {
                    // 无效路线标记友好提示，不影响列表展示
                    vo.setSendTime("路线无法计算");
                    vo.setDistance((String) timeDistanceMap.get("errorMsg"));
                }
            });

            // 5. 构造分页Map
            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);    // 订单列表（第一）
            pageResult.put("total", orderPage.getTotal());  // 总条数（第二）
            pageResult.put("current", orderPage.getCurrent()); // 当前页（第三）
            pageResult.put("pages", orderPage.getPages());   // 总页数（第四）
            pageResult.put("size", orderPage.getSize());     // 每页条数（第五）

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询待收货的订单
     */
    @Override
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus2(Map<String, Object> paramMap) {
        try {
            // 1. 解析参数
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            // 2. 参数校验
            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            // 3. 分页查询订单（仅条件改为orderStatus=2）
            IPage<OrderListByOutUserIdVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderListByOutUserIdVO> orderPage = orderUserDao.selectOrderListByOutUserIdAndStatus2(page, outUserId);
            List<OrderListByOutUserIdVO> orderList = orderPage.getRecords();

            // 4. 处理字段格式化（包含所有要求的字段，新增：无效路线标记）
            orderList.forEach(vo -> {
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述（帮我送/帮我取）
                // 计算timeRange和distance并赋值
                Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                        vo.getPickAddress(),
                        vo.getReceiveAddress(),
                        vo.getOrderTime()
                );
                boolean isValid = (boolean) timeDistanceMap.get("isValid");
                if (isValid) {
                    vo.setSendTime((String) timeDistanceMap.get("timeRange"));
                    vo.setDistance((String) timeDistanceMap.get("distance"));
                } else {
                    vo.setSendTime("路线无法计算");
                    vo.setDistance((String) timeDistanceMap.get("errorMsg"));
                }
            });

            // 5. 构造分页Map（LinkedHashMap保证顺序：records → total → current → pages → size）
            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);    // 订单列表（第一）
            pageResult.put("total", orderPage.getTotal());  // 总条数（第二）
            pageResult.put("current", orderPage.getCurrent()); // 当前页（第三）
            pageResult.put("pages", orderPage.getPages());   // 总页数（第四）
            pageResult.put("size", orderPage.getSize());     // 每页条数（第五）

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询orderStatus=2的订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 查询已完成的订单
     */
    @Override
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus4(Map<String, Object> paramMap) {
        try {
            // 1. 解析参数
            Integer outUserId = null;
            if (paramMap.get("outUserId") != null) {
                outUserId = paramMap.get("outUserId") instanceof Integer
                        ? (Integer) paramMap.get("outUserId")
                        : Integer.parseInt(paramMap.get("outUserId").toString());
            }
            Integer pageNum = 1;
            if (paramMap.get("pageNum") != null) {
                pageNum = paramMap.get("pageNum") instanceof Integer
                        ? (Integer) paramMap.get("pageNum")
                        : Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            }
            Integer pageSize = 10;
            if (paramMap.get("pageSize") != null) {
                pageSize = paramMap.get("pageSize") instanceof Integer
                        ? (Integer) paramMap.get("pageSize")
                        : Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = pageSize < 1 ? 10 : (pageSize > 100 ? 100 : pageSize);
            }

            // 2. 参数校验
            if (outUserId == null) {
                return Result.error("用户ID（outUserId）不能为空");
            }

            // 3. 分页查询订单（仅条件改为orderStatus=4）
            IPage<OrderListByOutUserIdVO> page = new Page<>(pageNum, pageSize);
            IPage<OrderListByOutUserIdVO> orderPage = orderUserDao.selectOrderListByOutUserIdAndStatus4(page, outUserId);
            List<OrderListByOutUserIdVO> orderList = orderPage.getRecords();

            // 4. 处理字段格式化（仅处理要求的字段，新增：无效路线标记）
            orderList.forEach(vo -> {
                vo.setOrderDetailsTypeDesc();  // 设置订单类型描述（帮我送/帮我取）
                // 计算timeRange和distance并赋值
                Map<String, Object> timeDistanceMap = calculateTimeRangeAndDistance(
                        vo.getPickAddress(),
                        vo.getReceiveAddress(),
                        vo.getOrderTime()
                );
                boolean isValid = (boolean) timeDistanceMap.get("isValid");
                if (isValid) {
                    vo.setSendTime((String) timeDistanceMap.get("timeRange"));
                    vo.setDistance((String) timeDistanceMap.get("distance"));
                } else {
                    vo.setSendTime("路线无法计算");
                    vo.setDistance((String) timeDistanceMap.get("errorMsg"));
                }
            });

            // 5. 构造分页Map（LinkedHashMap保证顺序：records → total → current → pages → size）
            Map<String, Object> pageResult = new LinkedHashMap<>();
            pageResult.put("records", orderList);    // 订单列表（第一）
            pageResult.put("total", orderPage.getTotal());  // 总条数（第二）
            pageResult.put("current", orderPage.getCurrent()); // 当前页（第三）
            pageResult.put("pages", orderPage.getPages());   // 总页数（第四）
            pageResult.put("size", orderPage.getSize());     // 每页条数（第五）

            return Result.success(pageResult);
        } catch (NumberFormatException e) {
            return Result.error("参数格式错误：outUserId/pageNum/pageSize必须为整数");
        } catch (Exception e) {
            return Result.error("查询orderStatus=4的订单列表失败：" + e.getMessage());
        }
    }
}