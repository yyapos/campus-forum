package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.OrderDao;
import com.shenkong.dto.OrderStatusDTO;
import com.shenkong.dto.ServiceOrderDTO;
import com.shenkong.dto.TakeoutRiderDTO;
import com.shenkong.entity.Order;
import com.shenkong.service.OrderService;
import com.shenkong.util.DistanceAndTime;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderDao orderDao;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private DistanceAndTime distanceAndTime;

    /**
     * 查询服务人员订单列表
     *
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<Order>> getAllServiceStaffOrders(Integer pageNum, Integer pageSize) {
        IPage<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> resultPage = orderDao.selectAllServiceStaffOrders(page);
        return Result.success(resultPage);
    }

    /**
     * 根据条件查询服务人员订单列表
     *
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<Order>> queryOrdersByFlexibleCondition(Integer pageNum, Integer pageSize, String orderInfo, String orderNum, String serviceStaffName, String orderStatus) {
        // 1. 分页参数校验
        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1 || pageSize > 100) pageSize = 10;

        // 2. 构造分页对象+查询数据
        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> resultPage = orderDao.selectOrdersByFlexibleCondition(
                page, orderInfo, orderNum, serviceStaffName, orderStatus
        );

        // 3. 关键判断：总条数为0 → 返回查不到提示
        if (resultPage.getTotal() == 0) {
            return Result.error("未查询到符合条件的订单");
        }

        // 4. 有数据 → 返回正常分页结果
        return Result.success(resultPage);
    }

    /**
     * 查询订单组状态列表
     *
     * @param
     * @return返回成功或失败信息
     */
    @Override
    public Result<List<OrderStatusDTO>> getOrderGroupStatusList() {
        List<OrderStatusDTO> statusList = orderDao.selectOrderGroupStatusList();
        return Result.success(statusList);
    }

    /**
     * 根据orderId查询订单全部信息
     *
     * @param
     * @return返回成功或失败信息
     */
    @Override
    public Result<Order> getOrderFullInfoById(Integer orderId) {
        // 1. 参数校验（orderId非空且为正整数）
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        // 2. 执行查询（关联所有表，返回完整信息）
        Order order = orderDao.selectOrderFullInfoById(orderId);

        // 3. 结果处理
        if (order != null) {
            return Result.success(order);
        } else {
            // 可能的原因：订单不存在、已删除、outUserId不是普通用户（被过滤）
            return Result.error("未查询到orderId=" + orderId + "的有效订单（订单可能已删除、不存在或关联用户角色不合理）");
        }
    }

    /**
     * 根据orderId删除订单
     *
     * @param
     * @return返回成功或失败信息
     */
    @Override
    public Result<String> deleteOrderById(Integer orderId) {
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        //用LambdaUpdateWrapper构造更新条件
        int updateRows = orderDao.update(
                Wrappers.lambdaUpdate(Order.class)
                        .set(Order::getDelflag, "1")  // 设置delflag=1（逻辑删除）
                        .eq(Order::getOrderId, orderId)  // 精准匹配订单ID
                        .eq(Order::getDelflag, "0")  // 仅删除未被删除的订单
        );

        if (updateRows > 0) {
            return Result.success("订单删除成功");
        } else {
            return Result.error("订单删除失败（订单不存在或已被删除）");
        }
    }
    // 修改订单状态（仅更新orderStatus，无需名称）
//    @Override
//    public Result<String> updateOrderStatus(Integer orderId, String newOrderStatus) {
//        if (orderId == null || orderId < 1) {
//            return Result.error("订单ID不能为空且必须为正整数");
//        }
//        if (newOrderStatus == null || newOrderStatus.trim().isEmpty()) {
//            return Result.error("新订单状态（orderStatus，dkey）不能为空");
//        }
//
//        int updateRows = orderDao.update(
//                Wrappers.lambdaUpdate(Order.class)
//                        .set(Order::getOrderStatus, newOrderStatus)
//                        .eq(Order::getOrderId, orderId)
//                        .eq(Order::getDelflag, "0")
//        );
//
//        return updateRows > 0 ? Result.success("订单状态修改成功") : Result.error("订单状态修改失败（订单不存在或已删除）");
//    }

    /**
     * 商家订单实现
     **/
    @Override
    public Result<IPage<Order>> getMerchantOrders(Integer pageNum, Integer pageSize) {
        // 分页参数校验（与服务人员一致）
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;

        IPage<Order> page = orderDao.selectMerchantOrders(new Page<>(pageNum, pageSize));
        return page.getTotal() > 0 ? Result.success(page) : Result.error("未查询到商家订单");
    }

    @Override
    public Result<IPage<Order>> queryMerchantOrdersByFlexibleCondition(Integer pageNum, Integer pageSize,
                                                                       String orderInfo, String orderNum,
                                                                       String merchantName, String orderStatus) {
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 10 : pageSize;

        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> resultPage = orderDao.selectMerchantOrdersByFlexibleCondition(
                page, orderInfo, orderNum, merchantName, orderStatus
        );

        return resultPage.getTotal() > 0 ? Result.success(resultPage) : Result.error("未查询到符合条件的商家订单");
    }

    @Override
    public Result<Order> getMerchantOrderById(Integer orderId) {
        // 参数校验（与服务人员一致）
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        Order order = orderDao.selectMerchantOrderById(orderId);
        if (order != null) {
            return Result.success(order);
        } else {
            return Result.error("未查询到orderId=" + orderId + "的有效商家订单（订单可能已删除、不存在或关联商家/用户角色不合理）");
        }
    }


    /**
     * 获取所有待服务订单
     *
     * @param currentSchoolId 当前服务人员选中的校区ID
     * @return
     */
    @Override
    public Result<List<ServiceOrderDTO>> getWaitingServiceOrders(Integer currentSchoolId,Integer outUserId) {
        // 1. 参数校验
        if (currentSchoolId == null) {
            return Result.error("校区ID不能为空");
        }

        // 2. 调用DAO查询原始数据 (不分页)
        List<ServiceOrderDTO> dtoList = orderDao.selectWaitingOrdersBySchoolId(currentSchoolId,outUserId);

        // 3. 业务数据处理 (遍历列表进行格式化)
        if (dtoList != null && !dtoList.isEmpty()) {
            for (ServiceOrderDTO dto : dtoList) {
                // 处理订单类型文本
                if (dto.getOrderDetailsType() != null) {
                    // 假设 0:帮我送, 1:帮我取 (根据您之前截图推断)
                    // 如果逻辑相反，请在此处互换
                    if (dto.getOrderDetailsType() == 0) {
                        dto.setTypeText("帮我送");
                    } else if (dto.getOrderDetailsType() == 1) {
                        dto.setTypeText("帮我取");
                    }
                } else {
                    dto.setTypeText("未知类型");
                }

            }
        }

        // 4. 返回结果
        return Result.success(dtoList);
    }

    /**
     * 接单
     *
     * @param orderId 订单ID
     * @param staffId 服务人员ID
     * @return
     */
    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public Result<String> acceptOrder(Integer orderId, Integer staffId) {
        if (orderId == null || staffId == null) {
            return Result.error("参数不完整");
        }

        // 执行 SQL 原子更新
        int rows = orderDao.acceptOrder(orderId, staffId);

        if (rows > 0) {
            return Result.success("接单成功");
        } else {
            return Result.error("接单失败：订单可能已被接走或您的账号权限不足");
        }
    }

    /**
     * 确认送达
     *
     * @param orderId 订单ID
     * @param staffId 服务人员ID
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> finishOrder(Integer orderId, Integer staffId) {
        // 1. 基础参数校验
        if (orderId == null || staffId == null) {
            return Result.error("确认送达失败：参数缺失");
        }

        // 2. 执行核心业务 SQL：状态由 2 (服务中) 变为 1 (待付款)
        // 注意：对应的 XML 也要确认已经去掉了更新余额的逻辑
        int rows = orderDao.completeOrderAndSettlement(orderId, staffId);

        // 3. 结果判定
        if (rows > 0) {
            // 更新成功，说明该单确实属于该人员，且原状态为 2
            // 修改提示语：告知人员后续步骤
            return Result.success("确认送达成功！请提醒用户完成支付，支付后收益将自动转入余额。");
        } else {
            // 失败原因：状态不是 2、非本人订单或订单已删除
            return Result.error("确认送达失败：订单状态异常或您无权操作此订单");
        }
    }

    /**
     * 获取服务人员自己的订单列表（服务中、已完成）
     *
     * @param staffId 当前登录的服务人员ID
     * @param type    2:服务中, 3:已完成
     */
    @Override
    public Result<List<ServiceOrderDTO>> getServiceStaffMyOrders(Integer staffId, Integer type) {
        List<String> statusList = new ArrayList<>();
        if (type == 2) {
            statusList.add("1"); // 待付款
            statusList.add("2"); // 待收货/服务中
        } else if (type == 3) {
            statusList.add("4"); // 已完成
        }

        List<ServiceOrderDTO> dtoList = orderDao.selectServiceOrdersByStaffId(staffId, statusList);

        if (dtoList != null && !dtoList.isEmpty()) {
            for (ServiceOrderDTO dto : dtoList) {
                // 1. 处理服务类型文本
                if (dto.getOrderDetailsType() != null) {
                    dto.setTypeText(dto.getOrderDetailsType() == 1 ? "帮我取" : "帮我送");
                }

                // 2. 状态文本处理
                // 如果是状态 1，为了提醒服务人员，覆盖为“等待用户支付”
                if ("1".equals(dto.getOrderStatus())) {
                    dto.setStatusText("等待用户支付");
                }
            }
        }
        return Result.success(dtoList);
    }


    /**
     * 获取外卖订单列表
     */
    @Override
    public Result<List<TakeoutOrderListVO>> getTakeoutOrderList(Integer outUserId, Integer type) {
        // 1. 获取实时状态字典映射
        Map<String, String> dictMap = orderDao.selectTakeoutDictionary().stream()
                .collect(Collectors.toMap(
                        item -> String.valueOf(item.getDkey()),
                        OrderStatusDTO::getDictionaryName
                ));

        // 2. 映射业务分类状态集合
        List<String> statusList = new ArrayList<>();
        if (type == 1) {
            statusList.add("1"); // 待付款
        } else if (type == 2) {
            // 包含：待收货(2)、待接单(3)、待出餐(5)、待取货(6)、配送中(7)
            statusList.addAll(Arrays.asList("2", "3", "5", "6", "7"));
        } else if (type == 3) {
            statusList.add("4"); // 已完成
        } else {
            statusList.addAll(Arrays.asList("1", "2", "3", "4", "5", "6", "7"));
        }

        // 3. 执行数据库查询
        List<Order> orders = orderDao.selectTakeoutOrders(outUserId, statusList);

        // 4. 转换并组装 VO 数据
        DateTimeFormatter hms = DateTimeFormatter.ofPattern("HH:mm");
        LocalDateTime now = LocalDateTime.now();
        long expireTime = 86400; // Redis 缓存时长统一设为 24 小时

        List<TakeoutOrderListVO> voList = orders.stream().map(order -> {
            TakeoutOrderListVO vo = new TakeoutOrderListVO();
            BeanUtils.copyProperties(order, vo);
            vo.setOrderTime(order.getOrderTime().toString());

            String status = order.getOrderStatus();

            // 统一展示状态文字：将后台细分状态码强转为用户可感知的“待收货”
            if (Arrays.asList("2", "3", "5", "6", "7").contains(status)) {
                vo.setStatusText("待收货");
            } else {
                vo.setStatusText(dictMap.getOrDefault(status, "未知状态"));
            }

            // 获取或计算预估时间
            String redisKey = "ORDER_ESTIMATE:" + order.getOrderNum();
            Object cachedTime = redisUtil.getValue(redisKey);

            if (cachedTime != null) {
                vo.setEstimatedTime(cachedTime.toString());
            } else {
                if ("1".equals(status)) {
                    // 待付款订单：基于当前进入页面的实时时间预估
                    vo.setEstimatedTime(now.plusMinutes(30).format(hms) + "-" + now.plusMinutes(60).format(hms));
                } else {
                    // 已下单订单：基于原始下单时间回退计算范围，防止数据穿越
                    vo.setEstimatedTime(order.getOrderTime().plusMinutes(30).format(hms) + "-" + order.getOrderTime().plusMinutes(60).format(hms));
                }
            }

            vo.setGoodsItems(orderDao.selectTakeoutOrderItems(order.getOrderId()));
            List<TakeoutOrderItemVO> items = orderDao.selectTakeoutOrderItems(order.getOrderId());
            this.fillSpecInfoLocally(items); // 填充 specInfo 文字
            vo.setGoodsItems(items);
            return vo;
        }).collect(Collectors.toList());

        return Result.success(voList);
    }

    /**
     * 获取外卖订单详情 (已整合实时计费、金额固化及动态字典映射)
     */
    @Override
    public Result<TakeoutOrderDetailVO> getTakeoutOrderDetail(Integer orderId) {
        // 1. 查询订单主表信息（包含商家地址关联）
        Order order = orderDao.selectOrderById(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }

        // 2. 获取实时状态字典列表
        List<OrderStatusDTO> dictList = orderDao.selectTakeoutDictionary();

        // 转换为 Map 方便查询
        Map<String, String> dictMap = dictList.stream()
                .collect(Collectors.toMap(
                        item -> String.valueOf(item.getDkey()),
                        OrderStatusDTO::getDictionaryName
                ));

        // 3. 【核心优化】：动态获取 dkey 为 "2" 的字典名称
        String dynamicStatusName = dictList.stream()
                .filter(item -> "2".equals(String.valueOf(item.getDkey())))
                .map(OrderStatusDTO::getDictionaryName)
                .findFirst()
                .orElse("待收货"); // 保底值

        // 4. 组装详情 VO 基础数据
        TakeoutOrderDetailVO detailVO = new TakeoutOrderDetailVO();
        BeanUtils.copyProperties(order, detailVO);
        detailVO.setOrderTime(order.getOrderTime().toString());
        detailVO.setRemark(order.getServiceName());
        detailVO.setContactTel(order.getContactTel());
        detailVO.setPayType("在线支付");

        String status = order.getOrderStatus();

        // 将强转文字改为动态名称
        if (Arrays.asList("2", "3", "5", "6", "7").contains(status)) {
            detailVO.setStatusText(dynamicStatusName);
        } else {
            detailVO.setStatusText(dictMap.getOrDefault(status, "处理中"));
        }

        // 5. 预估送达时间处理
        String redisKey = "ORDER_ESTIMATE:" + order.getOrderNum();
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter hms = DateTimeFormatter.ofPattern("HH:mm");
        long expireTime = 86400;

        if (Arrays.asList("1", "2", "3", "5", "6", "7").contains(status)) {
            Object cachedValue = redisUtil.getValue(redisKey);
            if ("1".equals(status)) {
                String currentRange = now.plusMinutes(30).format(hms) + "-" + now.plusMinutes(60).format(hms);
                redisUtil.setValueEx(redisKey, currentRange, expireTime);
                detailVO.setEstimatedTime(currentRange);
            } else {
                if (cachedValue != null) {
                    detailVO.setEstimatedTime(cachedValue.toString());
                } else {
                    String fallbackRange = order.getOrderTime().plusMinutes(30).format(hms) +
                            "-" + order.getOrderTime().plusMinutes(60).format(hms);
                    detailVO.setEstimatedTime(fallbackRange);
                }
            }
        }

        // 6. 费用计算逻辑
        List<TakeoutOrderItemVO> items = orderDao.selectTakeoutOrderItems(orderId);
        this.fillSpecInfoLocally(items);
        detailVO.setGoodsItems(items);
        if (items != null && !items.isEmpty()) {
            BigDecimal goodsSum = items.stream()
                    .filter(i -> i.getGoodsPrice() != null)
                    .map(i -> i.getGoodsPrice().multiply(new BigDecimal(i.getGoodsNum())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if ("1".equals(status)) {
                // 付款前：实时计算运费
                BigDecimal liveDeliveryFee = getCalculateDeliveryFee(order.getMerchantAddress(), order.getAddress());
                detailVO.setDeliveryFee(liveDeliveryFee);
                detailVO.setTotalAmount(goodsSum.add(liveDeliveryFee));
            } else {
                // 付款后：使用数据库金额快照
                detailVO.setDeliveryFee(order.getPaymentAmount().subtract(goodsSum));
                detailVO.setTotalAmount(order.getPaymentAmount());
            }
        }

        // 7. 关联查询骑手信息
        TakeoutRiderDTO riderInfo = orderDao.selectRiderInfoByOrderNum(order.getOrderNum());
        if (riderInfo != null) {
            detailVO.setCourierName(riderInfo.getRiderName());
            detailVO.setCourierPhone(riderInfo.getRiderTel());
        }

        return Result.success(detailVO);
    }

    /**
     * 内部私有方法：计算运费逻辑
     */
    private BigDecimal getCalculateDeliveryFee(String merchantAddress, String userAddress) {
        if (merchantAddress == null || userAddress == null) return new BigDecimal("2.00");
        try {
            // 1. 获取基础规则 (从 t_rider_rule 表读取)
            Map<String, Object> rule = orderDao.selectRiderRule();
            BigDecimal perKmFee = rule != null ? new BigDecimal(rule.get("perKmFee").toString()) : new BigDecimal("1.5");
            BigDecimal dayFee = rule != null ? new BigDecimal(rule.get("dayFee").toString()) : new BigDecimal("1.0");
            BigDecimal nightFee = rule != null ? new BigDecimal(rule.get("nightFee").toString()) : new BigDecimal("3.0");

            // 2. 获取距离并转化为公里
            Map<String, String> res = distanceAndTime.generateOrderId(merchantAddress, userAddress);
            String distStr = res.get("totalDistance");
            if (distStr == null || "0米".equals(distStr)) return new BigDecimal("2.00");

            BigDecimal distanceKm = new BigDecimal(distStr.replace("米", ""))
                    .divide(new BigDecimal("1000"), 4, RoundingMode.HALF_UP);

            // 3. 计算最终运费：(距离 * 单价) + 时段附加费
            BigDecimal baseDistanceFee = distanceKm.multiply(perKmFee);
            LocalTime nowTime = LocalTime.now();
            BigDecimal extraTimeFee;

            // 白天 08:00 - 20:00 附加费规则
            if (nowTime.isAfter(LocalTime.of(8, 0)) && nowTime.isBefore(LocalTime.of(20, 0))) {
                extraTimeFee = dayFee;
            } else {
                extraTimeFee = nightFee;
            }

            return baseDistanceFee.add(extraTimeFee).setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            return new BigDecimal("2.00");
        }
    }

    /**
     * 商家端外卖订单列表查询逻辑
     * 后端仅提供核心数据，不包含 UI 交互状态（由前端自行处理）
     */
    @Override
    public Result<List<MerchantTakeoutOrderVO>> getMerchantTakeoutOrderList(Integer merchantId, Integer type) {
        // 1. 基础参数校验
        if (merchantId == null || type == null) {
            return Result.error("参数不完整");
        }

        // 2. 获取外卖状态字典映射 (preId=15)
        // 逻辑：将物理状态码映射为商家端可见的文字标签
        Map<String, String> dictMap = orderDao.selectTakeoutDictionary().stream()
                .collect(Collectors.toMap(
                        item -> String.valueOf(item.getDkey()),
                        OrderStatusDTO::getDictionaryName
                ));

        // 3. 根据前端 Tab 类型映射数据库实际物理状态码
        // 1:待出餐->'3', 2:待取货->'6', 3:配送中->'7', 4:已完成->'4'
        List<String> statusList = new ArrayList<>();
        if (type == 1) {
            statusList.addAll(Arrays.asList("3", "5")); // 待出餐：包含 3 和 5
        } else if (type == 2) {
            statusList.add("6"); // 待取货
        } else if (type == 3) {
            statusList.add("7"); // 配送中
        } else if (type == 4) {
            statusList.add("4"); // 已完成
        }

        // 4. 执行数据库关联查询 (使用修正后的 SQL 映射：outUserName, contactTel)
        List<MerchantTakeoutOrderVO> voList = orderDao.selectMerchantTakeoutOrders(merchantId, statusList);

        // 5. 循环处理业务逻辑、Redis 缓存与商品数据
        if (voList != null && !voList.isEmpty()) {
            for (MerchantTakeoutOrderVO vo : voList) {
                String status = vo.getOrderStatus();

                // --- A. 从 Redis 获取预估送达时间范围 ---
                // 缓存有效期为 1 天，确保订单周期内显示一致
                String redisKey = "ORDER_ESTIMATE:" + vo.getOrderNum();
                Object cachedTime = redisUtil.getValue(redisKey);
                if (cachedTime != null) {
                    vo.setDeliveryTimeRange(cachedTime.toString() + "之间送达"); //
                } else {
                    vo.setDeliveryTimeRange("尽快送达");
                }

                // --- B. 设置状态描述文字 (动态字典映射) ---
                if ("3".equals(status) || "5".equals(status)) {
                    // 物理状态 3 (待接单) 对应商家端显示的字典 5 (待出餐)
                    vo.setStatusText(dictMap.getOrDefault("5", "待出餐"));
                } else {
                    vo.setStatusText(dictMap.getOrDefault(status, "未知状态"));
                }

                // --- C. 动态生成底部描述文案 ---
                if ("6".equals(status)) vo.setRiderStatusText("出餐已完成，等待骑手取货"); //
                else if ("7".equals(status)) vo.setRiderStatusText("骑手已取餐，正在配送中"); //
                else if ("4".equals(status)) vo.setRiderStatusText("订单已完成"); //
                else vo.setRiderStatusText("");

                // --- D. 填充商品明细与总件数统计 ---
                List<TakeoutOrderItemVO> items = orderDao.selectTakeoutOrderItems(vo.getOrderId());
                this.fillSpecInfoLocally(items);
                vo.setGoodsItems(items); //
                if (items != null) {
                    int totalCount = items.stream().mapToInt(TakeoutOrderItemVO::getGoodsNum).sum();
                    vo.setTotalGoodsCount(totalCount); //
                }
            }
        }

        return Result.success(voList);
    }

    /**
     * 商家确认完成订单逻辑
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> finishPreparation(Integer orderId, Integer merchantId) {
        // 1. 基础参数非空校验
        if (orderId == null || merchantId == null) {
            return Result.error("操作失败：参数不完整");
        }

        // 2. 调用 DAO 执行原子更新
        int rows = orderDao.completeFoodPreparation(orderId, merchantId);

        // 3. 处理业务结果
        if (rows > 0) {
            // 更新成功，订单会从商家的“待出餐”Tab 消失，进入“待取货”Tab
            return Result.success("确认出餐成功，请等待骑手取货");
        } else {
            // 更新失败的常见原因：
            // - 订单状态已经不是 '3'（可能已被取消或已被其他管理员处理）
            // - merchantId 不匹配（商家越权操作）
            return Result.error("操作失败：订单状态异常或无权操作此订单");
        }
    }


    @Override
    public Result<Double> getTodayEarnings(Integer merchantId) {
        String today = LocalDate.now().toString();
        List<String> todayEarnings = this.orderDao.getTodayEarnings(merchantId, today);
        System.out.println(todayEarnings);
        if (todayEarnings != null && !todayEarnings.isEmpty()) {
            Double sum = 0.00;
            for (String todayEarning : todayEarnings) {
                sum += Double.parseDouble(todayEarning);
            }
            return Result.success(sum);
        } else {
            return Result.success(0.00);
        }
    }

    @Override
    public Result<Double> getAllEarnings(Integer merchantId) {
        List<String> allEarnings = this.orderDao.getAllEarnings(merchantId);
        System.out.println(allEarnings);
        if (allEarnings != null && !allEarnings.isEmpty()) {
            Double sum = 0.00;
            for (String allEarning : allEarnings) {
                sum += Double.parseDouble(allEarning);
            }
            return Result.success(sum);
        } else {
            return Result.success(0.00);
        }
    }



    /**
     * 商家端获取进行中的订单列表
     */
    @Override
    public Result<List<MerchantTakeoutOrderVO>> getMerchantOngoingOrderList(Integer merchantId) {
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }

        // 1. 获取外卖状态字典 (preId=15)，用于状态文字转换
        Map<String, String> dictMap = orderDao.selectTakeoutDictionary().stream()
                .collect(Collectors.toMap(
                        item -> String.valueOf(item.getDkey()),
                        OrderStatusDTO::getDictionaryName
                ));

        // 2. 定义“进行中”包含的物理状态：3(商家接单/制作中), 6(出餐完成/待取货), 7(骑手配送中)
        List<String> ongoingStatusList = Arrays.asList("3", "6", "7");

        // 3. 批量查询进行中的订单
        List<MerchantTakeoutOrderVO> voList = orderDao.selectMerchantOngoingOrders(merchantId, ongoingStatusList);

        if (voList != null && !voList.isEmpty()) {
            for (MerchantTakeoutOrderVO vo : voList) {
                String status = vo.getOrderStatus();

                // --- 动态设置状态文字 (StatusText) 和 底部描述 (RiderStatusText) ---
                if ("3".equals(status)) {
                    vo.setStatusText(dictMap.getOrDefault("5", "待出餐")); // 映射为字典里的“待出餐”
                    vo.setRiderStatusText("正在制作中，请尽快出餐");
                } else if ("6".equals(status)) {
                    vo.setStatusText(dictMap.getOrDefault("6", "待取货"));
                    vo.setRiderStatusText("已出餐完成，等待骑手取货");
                } else if ("7".equals(status)) {
                    vo.setStatusText(dictMap.getOrDefault("7", "配送中"));
                    vo.setRiderStatusText("骑手已取货，正在送往目的地");
                }

                // --- 填充商品详情与总件数统计 ---
                List<TakeoutOrderItemVO> items = orderDao.selectTakeoutOrderItems(vo.getOrderId());
                this.fillSpecInfoLocally(items);
                vo.setGoodsItems(items);
                if (items != null) {
                    // 统计总件数
                    int totalCount = items.stream().mapToInt(TakeoutOrderItemVO::getGoodsNum).sum();
                    vo.setTotalGoodsCount(totalCount);
                }

                // --- 格式化预计收入 ---
                if (vo.getEstimatedIncome() != null) {
                    vo.setEstimatedIncome(vo.getEstimatedIncome().setScale(2, BigDecimal.ROUND_HALF_UP));
                }
            }
        }

        return Result.success(voList);
    }




    // 合伙人端统计我的商户信息

    /**
     * 合伙人端获取商户订单统计信息
     * @param partnerId 合伙人ID
     * @return 统计结果
     */
    @Override
    public Result<PartnerStatsVO> getPartnerMerchantOrderStats(Integer partnerId) {
        if (partnerId == null || partnerId < 1) {
            return Result.error("查询失败：合伙人ID非法");
        }
        PartnerStatsVO stats = orderDao.selectPartnerMerchantOrderStats(partnerId);
        if (stats == null) {
            stats = new PartnerStatsVO();
            stats.setAllTotalOrders(0);
            stats.setTodayTotalOrders(0);
        }
        return Result.success(stats);
    }

    /**
     * 获取合伙人订单列表
     * @param partnerId 合伙人ID
     * @return 订单列表
     */
    @Override
    public Result<List<PartnerOrderVO>> getPartnerOrderList(Integer partnerId) {
        // 1. 参数校验
        if (partnerId == null || partnerId < 1) {
            return Result.error("查询失败：合伙人ID不能为空");
        }
        List<PartnerOrderVO> orderList = orderDao.selectPartnerOrderList(partnerId);
        return Result.success(orderList);
    }

    /**
     * 获取合伙人商户列表
     * @param partnerId 合伙人ID
     * @return 商户列表
     */
    @Override
    public Result<List<PartnerMerchantVO>> getMerchantListByPartner(Integer partnerId) {
        if (partnerId == null || partnerId < 1) {
            return Result.error("参数错误：合伙人ID缺失");
        }
        List<PartnerMerchantVO> merchants = orderDao.selectMerchantListByPartnerId(partnerId);
        return Result.success(merchants);
    }
    @Override
    public Result<MerchantDataVO> getMerchantTodayData(Integer merchantId) {
        if (merchantId == null || merchantId < 1) {
            return Result.error("获取统计数据失败：请选择有效的商家");
        }
        MerchantDataVO stats = orderDao.selectMerchantTodayData(merchantId);
        if (stats == null || stats.getTodayOrderCount() == null) {
            stats = MerchantDataVO.builder()
                    .todayTurnover(BigDecimal.ZERO)
                    .todayOrderCount(0)
                    .completedOrderCount(0)
                    .build();
        }
        return Result.success(stats);
    }

    /**
     * 独立实现：将订单项中的 modelIds (12,14) 转换为 specInfo (大杯、加冰)
     */
    private void fillSpecInfoLocally(List<TakeoutOrderItemVO> items) {
        if (items == null || items.isEmpty()) return;

        // 1. 收集所有需要查询的规格ID
        Set<Integer> allModelIds = new HashSet<>();
        for (TakeoutOrderItemVO item : items) {
            if (item.getModelIds() != null && !item.getModelIds().isEmpty()) {
                String[] ids = item.getModelIds().split(",");
                for (String id : ids) {
                    allModelIds.add(Integer.parseInt(id.trim()));
                }
            }
        }

        if (allModelIds.isEmpty()) {
            items.forEach(i -> i.setSpecInfo("无规格"));
            return;
        }

        // 2. 批量从数据库查询 modelName
        List<com.shenkong.entity.Model> modelList = orderDao.selectModelNamesByIds(new ArrayList<>(allModelIds));
        Map<Integer, String> nameMap = modelList.stream()
                .collect(Collectors.toMap(com.shenkong.entity.Model::getModelId, com.shenkong.entity.Model::getModelName));

        // 3. 遍历回填 specInfo
        for (TakeoutOrderItemVO item : items) {
            if (item.getModelIds() != null && !item.getModelIds().isEmpty()) {
                String spec = Arrays.stream(item.getModelIds().split(","))
                        .map(id -> nameMap.getOrDefault(Integer.valueOf(id.trim()), "未知规格"))
                        .collect(Collectors.joining("、"));
                item.setSpecInfo(spec);
            } else {
                item.setSpecInfo("无规格");
            }
        }
    }
}
