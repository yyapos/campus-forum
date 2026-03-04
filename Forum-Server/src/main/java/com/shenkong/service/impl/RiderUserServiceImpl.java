package com.shenkong.service.impl;

import cn.hutool.crypto.digest.MD5;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderUserDao;
import com.shenkong.dto.*;
import com.shenkong.entity.*;
import com.shenkong.service.RiderUserService;
import com.shenkong.util.*;
import com.shenkong.vo.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RiderUserServiceImpl implements RiderUserService {
    @Autowired
    private RiderUserDao riderUserDao;
    @Autowired
    private FileUploadUtil fileUploadUtil;
    @Autowired
    private JwtHelper jwtHelper;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private DistanceAndTime distanceAndTime;
    @Value(value="${amap.key}")
    private String amapKey;
    @Value("${file.upload.default-avatar}")
    private String defaultAvatar; // 默认头像
    @Value("${file.upload.access-path}")
    private String fileAccessPath; // 图片访问前缀

    // Redis KEY前缀
    private static final String REDIS_ORDER_ESTIMATE = "ORDER_ESTIMATE:";
    //商家经纬度缓存前缀
    private static final String REDIS_MERCHANT_LNG_LAT = "MERCHANT_LNG_LAT:";
    // 30天过期时间
    private static final int MERCHANT_LNG_LAT_EXPIRE = 2592000;
    // 10公里（米）
    private static final int MAX_DISTANCE = 10000;
    // 白天时段（8:00-20:00）
    private static final int DAY_START_HOUR = 8;
    private static final int DAY_END_HOUR = 20;
    // Token 前缀（Redis 存储有效 Token）
    private static final String REDIS_TOKEN_PREFIX = "rider:token:";
    // Token 黑名单前缀（Redis 存储已退出的 Token）
    private static final String REDIS_TOKEN_BLACKLIST_PREFIX = "rider:token:blacklist:";
    // 通知类型映射（数字→中文）
    private static final Map<Integer, String> NOTICE_TYPE_MAP = new HashMap<>();
    static {
        NOTICE_TYPE_MAP.put(1, "系统通知");
        NOTICE_TYPE_MAP.put(2, "订单通知");
        NOTICE_TYPE_MAP.put(3, "提现通知");
    }
    //买家经纬度缓存前缀（地址MD5作为后缀）
    private static final String REDIS_BUYER_LNG_LAT = "BUYER_LNG_LAT:";
    //缓存过期时间：30天（秒）
    private static final int CACHE_EXPIRE_SECONDS = 2592000;
    //高德骑行路径规划API URL
    private static final String AMAP_DIRECTION_URL = "https://restapi.amap.com/v5/direction/bicycling";
    //订单状态-已接单
    private static final String ORDER_STATUS_RECEIVED = "5";
    //骑手接单状态-6
    private static final String RIDER_ORDER_STATUS = "6";
    //取货状态值
    private static final String TAKE_GOODS_STATUS = "7";
    //出餐完成状态（t_order的orderStatus=6）
    private static final String MEAL_FINISH_STATUS = "6";
    //距离单位转换：米→公里
    private static final BigDecimal M_TO_KM = new BigDecimal("1000");
    //时间格式化器
    private static final DateTimeFormatter ORDER_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    // 订单完成状态值
    private static final String ORDER_COMPLETE_STATUS = "4";
    // 骑手订单完成状态值
    private static final String RIDER_ORDER_COMPLETE_STATUS = "4";
    // 系统启动预热商家地址缓存
    /**
     * 系统首次启动时执行，提前缓存所有商家的经纬度
     * 解决新环境Redis无缓存时，首次业务调用集中触发高德API的问题
     */
    @PostConstruct
    public void preloadMerchantLngLatCache() {
        try {
            // 1. 查询所有有效商家（未删除、地址非空）
            List<Merchant> allMerchant = riderUserDao.selectAllValidMerchant();
            if (allMerchant.isEmpty()) {
                System.out.println("【预热缓存】无有效商家，无需预热");
                return;
            }

            System.out.println("【预热缓存】开始预热" + allMerchant.size() + "个商家的经纬度...");
            int successCount = 0;
            int failCount = 0;

            // 2. 逐个处理商家地址，调用高德API并缓存（严格控频）
            for (Merchant merchant : allMerchant) {
                if (!StringUtils.hasText(merchant.getAddress())) {
                    failCount++;
                    continue;
                }

                try {
                    // 调用原有缓存方法，触发Redis缓存写入
                    getMerchantLngLat(
                            merchant.getMerchantId().toString(),
                            merchant.getAddress(),
                            true // 按merchantId缓存
                    );
                    successCount++;

                    // 控制预热时的API调用频率（免费版建议1次/秒）
                    Thread.sleep(1000); // 1秒调用1次，避免触发QPS限制
                } catch (Exception e) {
                    System.out.println("【预热缓存】商家ID：" + merchant.getMerchantId() + "，地址：" + merchant.getAddress() + " 预热失败：" + e.getMessage());
                    failCount++;
                    // 失败后也延迟，避免高频失败请求
                    Thread.sleep(500);
                }
            }

            System.out.println("【预热缓存】完成！成功：" + successCount + "个，失败：" + failCount + "个");
        } catch (Exception e) {
            System.out.println("【预热缓存】整体执行异常：" + e.getMessage());
            e.printStackTrace();
        }
    }
    // 骑手登录（生成 Token 并存储）
    @Override
    public Result<?> riderLogin(String tel, String pwd) {
        // 1. 参数非空校验
        if (!StringUtils.hasText(tel)) {
            return Result.error("登录账号（手机号）不能为空");
        }
        if (!StringUtils.hasText(pwd)) {
            return Result.error("登录密码不能为空");
        }
        // 2. 校验手机号格式（11位数字）
        if (tel.length() != 11 || !tel.matches("^[0-9]{11}$")) {
            return Result.error("手机号格式错误，必须为11位数字");
        }
        // 3. 根据手机号查询骑手（仅查询未删除、审核通过的骑手）
        Rider rider = riderUserDao.selectRiderByTel(tel);
        if (rider == null) {
            return Result.error("账号不存在或已被删除");
        }
//        // 4. 校验审核状态（仅审核通过的骑手可登录）
//        if (!"2".equals(rider.getStatus())) {
//            String statusDesc = "1".equals(rider.getStatus()) ? "待审核" : "审核失败";
//            return Result.error("账号未激活：" + statusDesc + "，无法登录");
//        }
        // 5. 密码比对
        if (!pwd.equals(rider.getPwd())) {
            return Result.error("密码错误，请重新输入");
        }

        // 6. 生成 JWT Token（有效期7天）
        String token = jwtHelper.createToken(rider.getRiderId(), rider.getNickName());
        // 7. 将 Token 存入 Redis（有效 Token，过期时间与 JWT 一致）
        long expireSeconds = (jwtHelper.extractExpiration(token).getTime() - System.currentTimeMillis()) / 1000;
        redisUtil.setValueEx(REDIS_TOKEN_PREFIX + token, rider.getRiderId(), expireSeconds);

        // 8. 组装返回 VO（包含 Token）
        RiderLoginVO loginVO = new RiderLoginVO();
        loginVO.setRiderId(rider.getRiderId());
        loginVO.setRiderName(rider.getRiderName());
        loginVO.setTel(rider.getTel());
        loginVO.setSex(rider.getSex());
        loginVO.setAddress(rider.getAddress());
        loginVO.setEmergencyContact(rider.getEmergencyContact());
        loginVO.setNickName(rider.getNickName());
        loginVO.setRiderAvatar(rider.getRiderAvatar());
        loginVO.setStatus(rider.getStatus());
        loginVO.setDelflag(rider.getDelflag());
        loginVO.setWithdrawal(rider.getWithdrawal());
        loginVO.setStatusName("2".equals(rider.getStatus()) ? "审核通过" : "未申请成为骑手");
        loginVO.setToken(token);
        // 查询订单总数
        Integer orderCount = riderUserDao.selectRiderOrderCount(rider.getRiderId());
        loginVO.setOrderCount(orderCount == null ? 0 : orderCount);

        // 查询总里程
        BigDecimal mileage = riderUserDao.selectRiderOrderMileage(rider.getRiderId());
        loginVO.setMileage(mileage == null ? BigDecimal.ZERO : mileage);
        return Result.success(loginVO);
    }

    // 骑手注册
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> riderRegister(String tel, String pwd, String confirmPwd) {
        // 1. 基础参数校验（不变）
        if (!StringUtils.hasText(tel)) {
            return Result.error("手机号不能为空");
        }
        if (!StringUtils.hasText(pwd)) {
            return Result.error("密码不能为空");
        }
        if (!StringUtils.hasText(confirmPwd)) {
            return Result.error("确认密码不能为空");
        }

        // 2. 手机号格式校验（不变）
        if (tel.length() != 11 || !tel.matches("^[0-9]{11}$")) {
            return Result.error("手机号格式错误，必须为11位数字");
        }

        // 3. 密码一致性校验（不变）
        if (!pwd.equals(confirmPwd)) {
            return Result.error("两次输入的密码不一致，请重新输入");
        }

        // 4. 手机号唯一性校验（不变）
        Rider existRider = riderUserDao.selectRiderByTel(tel);
        if (existRider != null) {
            return Result.error("该手机号已注册，请勿重复注册");
        }

        // 5. 组装骑手对象
        Rider rider = new Rider();
        rider.setTel(tel);
        rider.setPwd(pwd);
        // 生成默认昵称：用户 + 7位随机数（1000000-9999999）
        rider.setNickName("用户" + (1000000 + new Random().nextInt(9000000)));
        rider.setWithdrawal(BigDecimal.ZERO); // 初始余额0
        rider.setRiderAvatar(defaultAvatar);
        rider.setStatus("0");
        rider.setDelflag("0");

        // 6. 插入数据库
        int insertResult = riderUserDao.insertRider(rider);
        if (insertResult <= 0) {
            return Result.error("注册失败，请重试");
        }
        // 插入注册成功的系统通知
        int noticeResult = riderUserDao.insertRiderRegisterNotice(rider.getRiderId());
        if (noticeResult <= 0) {
            throw new RuntimeException("注册成功，但系统通知插入失败");
        }
        return Result.success("注册成功");
    }

    // 退出登录
    @Override
    public Result<?> logout(String token) {
        // 1. 校验有效 Token 是否存在（过滤器已确保Token非空且有效）
        String validTokenKey = REDIS_TOKEN_PREFIX + token;
        if (!redisUtil.containsKey(validTokenKey)) {
            return Result.error("Token不存在，可能已退出登录");
        }

        // 2. 计算 Token 剩余有效期，加入黑名单
        long remainSeconds = (jwtHelper.extractExpiration(token).getTime() - System.currentTimeMillis()) / 1000;
        if (remainSeconds > 0) {
            redisUtil.setValueEx(REDIS_TOKEN_BLACKLIST_PREFIX + token, "1", remainSeconds);
        } else {
            redisUtil.setValue(REDIS_TOKEN_BLACKLIST_PREFIX + token, "1");
        }

        // 3. 删除有效 Token 记录
        redisUtil.delKey(validTokenKey);

        return Result.success("退出登录成功");
    }

    // 根据riderId查询骑手信息
    @Override
    public Result<RiderInfoVO> getRiderInfoById(Integer riderId, String token) {
        // 1. 骑手 ID 校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 查询骑手信息
        RiderInfoVO riderInfoVO = riderUserDao.selectRiderInfoById(riderId);
        if (riderInfoVO == null) {
            return Result.error("骑手不存在或已被删除");
        }

        return Result.success(riderInfoVO);
    }

    // 修改骑手信息
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> updateRiderInfo(RiderUpdateDTO updateDTO, String token) {
        // 1. 必传参数校验：riderId
        if (updateDTO.getRiderId() == null || updateDTO.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 校验骑手是否存在（未删除）
        Rider existRider = riderUserDao.selectRiderById(updateDTO.getRiderId());
        if (existRider == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 3. 可选参数校验：若修改tel，校验格式+唯一性
        if (StringUtils.hasText(updateDTO.getTel())) {
            // 3.1 手机号格式校验
            if (updateDTO.getTel().length() != 11 || !updateDTO.getTel().matches("^[0-9]{11}$")) {
                return Result.error("手机号格式错误，必须为11位数字");
            }
            // 3.2 手机号唯一性校验（排除当前骑手）
            Rider telExistRider = riderUserDao.selectRiderByTel(updateDTO.getTel());
            if (telExistRider != null && !telExistRider.getRiderId().equals(updateDTO.getRiderId())) {
                return Result.error("该手机号已被其他骑手注册，无法修改");
            }
        }

        // 4. 处理头像上传
        if (updateDTO.getAvatarFile() != null && !updateDTO.getAvatarFile().isEmpty()) {
            try {
                // 工具类逻辑：传有效文件→返回访问路径；格式错误→抛异常
                String riderAvatar = fileUploadUtil.uploadAvatar(updateDTO.getAvatarFile());
                updateDTO.setRiderAvatar(riderAvatar);
            } catch (IllegalArgumentException e) {
                return Result.error("头像上传失败：" + e.getMessage());
            } catch (Exception e) {
                return Result.error("头像上传失败：文件保存异常，请重试");
            }
        } else {
            // 如果没有上传头像文件，确保不修改原头像
            updateDTO.setRiderAvatar(null);
        }

        int updateResult = riderUserDao.updateRiderInfo(updateDTO);
        if (updateResult <= 0) {
            return Result.error("修改失败（无字段需要更新或数据无变化）");
        }

        return Result.success("修改成功");
    }

    // 根据riderId查询骑手余额
    @Override
    public Result<BigDecimal> getRiderWithdrawalById(Integer riderId, String token) {
        // 1. 骑手 ID 校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 查询骑手余额
        BigDecimal withdrawal = riderUserDao.selectRiderWithdrawalById(riderId);
        if (withdrawal == null) {
            return Result.error("骑手不存在或已被删除");
        }

        return Result.success(withdrawal);
    }

    // 骑手提现申请
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> applyWithdrawal(RiderApplyDTO applyDTO, String token) {
        // 1. 必传参数校验
        if (applyDTO.getRiderId() == null || applyDTO.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (applyDTO.getApplyMoney() == null || applyDTO.getApplyMoney().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("提现金额必须大于0");
        }
        if (applyDTO.getPlatformId() == null || applyDTO.getPlatformId() < 1) {
            return Result.error("提现平台ID不能为空且必须为正整数");
        }

        // 2. 校验骑手是否存在（未删除）
        Rider existRider = riderUserDao.selectRiderById(applyDTO.getRiderId());
        if (existRider == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 3. 校验提现平台是否存在
        Integer platformCount = riderUserDao.countPlatformById(applyDTO.getPlatformId());
        if (platformCount == null || platformCount == 0) {
            return Result.error("提现平台不存在（仅支持微信等已配置平台）");
        }

        // 4. 校验提现金额≤余额
        BigDecimal currentWithdrawal = riderUserDao.selectRiderWithdrawalById(applyDTO.getRiderId());
        if (currentWithdrawal == null) {
            return Result.error("骑手余额查询失败");
        }
        if (applyDTO.getApplyMoney().compareTo(currentWithdrawal) > 0) {
            return Result.error("提现金额超过当前余额，当前余额：" + currentWithdrawal + "元");
        }

        // 5. 组装提现申请数据
        applyDTO.setApplyStatus("1");
        applyDTO.setWithdrawal(currentWithdrawal);

        // 6. 插入提现申请记录
        int insertResult = riderUserDao.insertRiderApply(applyDTO);
        if (insertResult <= 0) {
            return Result.error("提现申请提交失败，请重试");
        }

        return Result.success("提现申请提交成功，待审核");
    }

    // 查询所有提现平台
    @Override
    public Result<List<PlatformVO>> getWithdrawalPlatforms() {
        List<PlatformVO> platformList = riderUserDao.selectAllWithdrawalPlatforms();
        if (platformList == null || platformList.isEmpty()) {
            return Result.error("暂无可用的提现平台");
        }
        return Result.success(platformList);
    }

    // 提现全部余额
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> applyAllWithdrawal(Integer riderId, Integer platformId, String token) {
        // 1. 基础参数校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (platformId == null || platformId < 1) {
            return Result.error("提现平台ID不能为空且必须为正整数");
        }

        // 2. 校验骑手是否存在
        Rider existRider = riderUserDao.selectRiderById(riderId);
        if (existRider == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 3. 校验提现平台是否存在
        Integer platformCount = riderUserDao.countPlatformById(platformId);
        if (platformCount == null || platformCount == 0) {
            return Result.error("提现平台不存在");
        }

        // 4. 查询骑手全部余额
        BigDecimal currentWithdrawal = riderUserDao.selectRiderWithdrawalById(riderId);
        if (currentWithdrawal == null) {
            return Result.error("骑手余额查询失败");
        }
        if (currentWithdrawal.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("当前余额为0，无需提现");
        }

        // 5. 组装提现申请DTO
        RiderApplyDTO applyDTO = new RiderApplyDTO();
        applyDTO.setRiderId(riderId);
        applyDTO.setApplyMoney(currentWithdrawal);
        applyDTO.setPlatformId(platformId);
        applyDTO.setWithdrawal(currentWithdrawal);
        applyDTO.setApplyStatus("1");

        // 6. 插入提现申请记录
        int insertResult = riderUserDao.insertRiderApply(applyDTO);
        if (insertResult <= 0) {
            return Result.error("全部余额提现申请提交失败，请重试");
        }

        return Result.success("全部余额提现申请提交成功，待审核");
    }

    // 根据riderId查询订单数量
    @Override
    public Result<Integer> getRiderOrderCount(Integer riderId, String token) {
        // 1. 骑手 ID 校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 查询订单数量
        Integer orderCount = riderUserDao.selectRiderOrderCount(riderId);

        return Result.success(orderCount);
    }

    // 申请成为骑手
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> uploadRiderIdCard(RiderImageDTO imageDTO, String token) {
        // 1. 基础参数校验
        if (imageDTO.getRiderId() == null || imageDTO.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(imageDTO.getRiderName())) {
            return Result.error("骑手姓名不能为空");
        }
        if (!StringUtils.hasText(imageDTO.getIdCard())) {
            return Result.error("身份证号不能为空");
        }
        // 身份证长度校验
        if (imageDTO.getIdCard().trim().length() != 18) {
            return Result.error("身份证号长度必须为18位");
        }
        // 图片校验
        if (imageDTO.getFrontImage() == null || imageDTO.getFrontImage().isEmpty()) {
            return Result.error("身份证正面图片不能为空");
        }
        if (imageDTO.getBackImage() == null || imageDTO.getBackImage().isEmpty()) {
            return Result.error("身份证反面图片不能为空");
        }

        // 查询骑手信息并校验审核状态
        Rider existRider = riderUserDao.selectRiderById(imageDTO.getRiderId());
        if (existRider == null || "1".equals(existRider.getDelflag())) {
            return Result.error("骑手不存在或已被删除");
        }
        String currentStatus = existRider.getStatus();
        // 状态2：审核通过（已成为骑手），禁止重复申请
        if ("2".equals(currentStatus)) {
            return Result.error("你已通过骑手审核，无需重复提交申请");
        }
        // 状态1：待审核（已有申请在处理），禁止重复提交
        if ("1".equals(currentStatus)) {
            return Result.error("你已有骑手申请待审核，请勿重复提交，耐心等待审核结果");
        }
        // 状态0（未提交）/3（审核失败）：允许提交，继续后续逻辑

        // 身份证唯一性校验（排除当前骑手）
        Integer repeatCount = riderUserDao.countRiderByCardId(imageDTO.getIdCard().trim(), imageDTO.getRiderId());
        if (repeatCount != null && repeatCount > 0) {
            return Result.error("该身份证号已被其他骑手使用，无法重复提交");
        }

        try {
            // 2. 上传身份证图片
            String frontImageUrl = fileUploadUtil.uploadAvatar(imageDTO.getFrontImage());
            String backImageUrl = fileUploadUtil.uploadAvatar(imageDTO.getBackImage());

            // 3. 插入图片记录
            int frontInsert = riderUserDao.insertRiderImage(imageDTO.getRiderId(), 1, frontImageUrl);
            int backInsert = riderUserDao.insertRiderImage(imageDTO.getRiderId(), 2, backImageUrl);
            if (frontInsert <= 0 || backInsert <= 0) {
                throw new RuntimeException("身份证图片记录插入失败");
            }

            // 4. 更新骑手姓名和身份证号
            int nameIdCardUpdate = riderUserDao.updateRiderNameAndIdCard(
                    imageDTO.getRiderId(), imageDTO.getRiderName(), imageDTO.getIdCard().trim()
            );
            if (nameIdCardUpdate <= 0) {
                throw new RuntimeException("骑手姓名和身份证号更新失败");
            }

            // 5. 更新审核状态为1（待审核）
            // 优化：无论原状态是0（未提交）还是3（审核失败），都更新为待审核
            int statusUpdate = riderUserDao.updateRiderStatus(imageDTO.getRiderId(), "1");
            if (statusUpdate <= 0) {
                throw new RuntimeException("骑手审核状态更新失败");
            }
            // 6.设置remark默认值为--
            int remarkUpdate = riderUserDao.updateRiderRemark(imageDTO.getRiderId(), "--");
            if (remarkUpdate <= 0) {
                throw new RuntimeException("骑手备注更新失败");
            }

            // 根据原状态返回不同提示语，提升用户体验
            String msg = "0".equals(currentStatus) ? "骑手申请提交成功，待审核" : "骑手重新申请提交成功，待审核";
            return Result.success(msg);
        } catch (IllegalArgumentException e) {
            return Result.error("图片上传失败：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("身份证图片上传失败：" + e.getMessage());
        }
    }

    // 分页查询骑手通知列表
    @Override
    public Result<IPage<RiderNoticeDTO>> getNoticeListByRiderId(Integer riderId, Integer pageNum, Integer pageSize, String token) {
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<RiderNotice> noticePage = new Page<>(pageNum, pageSize);

        IPage<RiderNotice> resultPage = riderUserDao.selectNoticeListByRiderId(noticePage, riderId);

        IPage<RiderNoticeDTO> dtoPage = new Page<>();
        BeanUtils.copyProperties(resultPage, dtoPage);
        dtoPage.setRecords(resultPage.getRecords().stream().map(notice -> {
            RiderNoticeDTO dto = new RiderNoticeDTO();
            BeanUtils.copyProperties(notice, dto);
            dto.setNoticeTypeName(NOTICE_TYPE_MAP.getOrDefault(notice.getNoticeType(), "未知通知"));
            return dto;
        }).collect(Collectors.toList()));

        return Result.success(dtoPage);
    }

    // 查询单条通知详情
    @Override
    public Result<RiderNoticeDTO> getNoticeById(Integer noticeId, String token) {
        if (noticeId == null || noticeId < 1) {
            return Result.error("通知ID不能为空且必须为正整数");
        }

        RiderNotice notice = riderUserDao.selectNoticeById(noticeId);
        if (notice == null) {
            return Result.error("通知不存在或已删除");
        }

        //从Token中提取骑手ID（仅做权限校验，过滤器已确保Token有效）
        Integer validRiderId = jwtHelper.extractUserId(token);
        if (!validRiderId.equals(notice.getRiderId())) {
            return Result.error("无权查看该通知");
        }

        RiderNoticeDTO dto = new RiderNoticeDTO();
        BeanUtils.copyProperties(notice, dto);
        dto.setNoticeTypeName(NOTICE_TYPE_MAP.getOrDefault(notice.getNoticeType(), "未知通知"));

        return Result.success(dto);
    }

    //骑手附近待接单订单查询
    @Override
    public Result<IPage<RiderNearbyOrderVO>> getNearbyWaitOrder(RiderNearbyOrderDTO dto, String token) {
        // 1. 入参校验
        if (dto.getRiderLng() == null || dto.getRiderLat() == null) {
            return Result.error("骑手经纬度不能为空");
        }
        if (dto.getRiderLng() < -180 || dto.getRiderLng() > 180) {
            return Result.error("经度范围必须在-180~180之间");
        }
        if (dto.getRiderLat() < -90 || dto.getRiderLat() > 90) {
            return Result.error("纬度范围必须在-90~90之间");
        }
        if (dto.getPageNum() == null || dto.getPageNum() < 1) {
            dto.setPageNum(1);
        }
        if (dto.getPageSize() == null || dto.getPageSize() < 1) {
            dto.setPageSize(10);
        }

        try {
            // 2. 查询所有有效商家
            List<Merchant> allMerchant = riderUserDao.selectAllValidMerchant();
            if (allMerchant.isEmpty()) {
                return Result.success(new Page<>());
            }

            // 3. 筛选10公里内的商家（已整合通用方法）
            List<Integer> nearbyMerchantIds = new ArrayList<>();
            for (Merchant merchant : allMerchant) {
                if (!StringUtils.hasText(merchant.getAddress())) {
                    continue;
                }

                try {
                    // 调用通用方法获取商家经纬度（按merchantId缓存）
                    String merchantLngLatStr = getMerchantLngLat(
                            merchant.getMerchantId().toString(),
                            merchant.getAddress(),
                            true
                    );
                    String[] lngLatArr = merchantLngLatStr.split(",");
                    Double lng = Double.parseDouble(lngLatArr[0]);
                    Double lat = Double.parseDouble(lngLatArr[1]);

                    // 计算骑手与商家的直线距离（米）
                    double distance = calculateDistance(
                            dto.getRiderLat(), dto.getRiderLng(),
                            lat, lng
                    );

                    // 筛选10公里内商家
                    if (distance <= MAX_DISTANCE) {
                        nearbyMerchantIds.add(merchant.getMerchantId());
                    }
                } catch (RuntimeException e) {
                    // 地址解析失败，跳过该商家
                    continue;
                }
            }

            if (nearbyMerchantIds.isEmpty()) {
                return Result.success(new Page<>());
            }

            // 4. 分页查询待接单订单
            Page<RiderNearbyOrderVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
            IPage<RiderNearbyOrderVO> orderPage = riderUserDao.selectMerchantWaitOrder(page, nearbyMerchantIds);
            if (orderPage.getRecords().isEmpty()) {
                return Result.success(orderPage);
            }

            // 5. 查询配送规则
            TRiderRule riderRule = riderUserDao.selectLatestRiderRule();
            if (riderRule == null) {
                return Result.error("未配置配送规则，请联系管理员");
            }

            // 6. 补充订单详情
            for (RiderNearbyOrderVO vo : orderPage.getRecords()) {
                String redisKey = REDIS_ORDER_ESTIMATE + vo.getOrderNum();
                Object redisValueObj = redisUtil.getValue(redisKey);
                String orderEstimate = redisValueObj == null ? null : String.valueOf(redisValueObj);
                vo.setOrderEstimate(orderEstimate);

                Map<String, String> distanceMap = distanceAndTime.generateOrderId(vo.getMerchantAddress(), vo.getOrderAddress());
                String distanceStr = distanceMap.get("totalDistance").replace("米", "");
                BigDecimal distanceKm = new BigDecimal(distanceStr)
                        .divide(new BigDecimal(1000), 2, RoundingMode.HALF_UP);
                vo.setDistance(distanceKm);

                vo.setPerKmFee(riderRule.getPerKmFee());
                BigDecimal timeFee = riderRule.getDayFee();
                vo.setTimeFee(timeFee);
                BigDecimal totalFee = riderRule.getPerKmFee().multiply(distanceKm)
                        .add(timeFee)
                        .setScale(2, RoundingMode.HALF_UP);
                vo.setTotalDeliveryFee(totalFee);
                BigDecimal profitDifference = totalFee.subtract(timeFee)
                        .setScale(2, RoundingMode.HALF_UP); // 总配送费 - 时段费
                vo.setProfitDifference(profitDifference);
            }

            return Result.success(orderPage);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询附近订单失败：" + e.getMessage());
        }
    }

    /**
     * 哈维正弦公式：计算两点间直线距离（米）
     */
    private double calculateDistance(double lat1, double lng1, double lat2, double lng2) {
        final int EARTH_RADIUS = 6371000; // 地球半径（米）
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lng1) - Math.toRadians(lng2);
        double s = 2 * Math.asin(Math.sqrt(
                Math.pow(Math.sin(a / 2), 2) +
                        Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)
        ));
        return s * EARTH_RADIUS;
    }

    //骑手接单
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> receiveOrder(OrderReceiveDTO dto) {
        // 1. 入参校验
        if (dto.getRiderId() == null || dto.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (dto.getRiderLng() == null || dto.getRiderLat() == null) {
            return Result.error("骑手经纬度不能为空");
        }
        if (dto.getRiderLng() < -180 || dto.getRiderLng() > 180) {
            return Result.error("经度范围必须在-180~180之间");
        }
        if (dto.getRiderLat() < -90 || dto.getRiderLat() > 90) {
            return Result.error("纬度范围必须在-90~90之间");
        }
        if (dto.getOrderId() == null || dto.getOrderId() < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        try {
            // 2. 查询并校验骑手信息
            Rider rider = riderUserDao.selectRiderById(dto.getRiderId());
            if (rider == null || "1".equals(rider.getDelflag())) {
                return Result.error("骑手不存在或已被删除");
            }
            if (!"2".equals(rider.getStatus())) { // 2=审核通过
                return Result.error("骑手未审核通过，无法接单");
            }
            if (!StringUtils.hasText(rider.getTel())) {
                return Result.error("骑手联系方式为空，无法接单");
            }

            // 3. 查询并校验订单信息
            Order order = riderUserDao.selectOrderByOrderId(dto.getOrderId(), "0"); // 0=未删除
            if (order == null) {
                return Result.error("订单不存在或已被删除");
            }

            // ===== 核心修改：扩展订单状态校验 =====
            String originalOrderStatus = order.getOrderStatus();
            // 校验订单状态只能是3（待接单）或6（待取货）
            if (!"3".equals(originalOrderStatus) && !"6".equals(originalOrderStatus)) {
                return Result.error("仅支持接待接单或待取货状态的订单");
            }

            // 6状态订单额外校验：t_rider_order中无该订单记录
            if ("6".equals(originalOrderStatus)) {
                Integer riderOrderCount = riderUserDao.countRiderOrderByOrderId(dto.getOrderId());
                if (riderOrderCount != null && riderOrderCount > 0) {
                    return Result.error("该待取货订单已被接单，无法重复接单");
                }
            } else {
                // 3状态订单原有校验：非待接单状态不允许接单
                if (!"3".equals(order.getOrderStatus())) {
                    return Result.error("订单非待接单状态，无法接单");
                }
                // 3状态订单原有校验：t_rider_order中无记录
                Integer riderOrderCount = riderUserDao.countRiderOrderByOrderId(dto.getOrderId());
                if (riderOrderCount != null && riderOrderCount > 0) {
                    return Result.error("该订单已被接单，无法重复接单");
                }
            }

            if (!StringUtils.hasText(order.getAddress())) {
                return Result.error("买家配送地址为空，无法计算配送距离");
            }

            // 4. 获取商家地址+经纬度（调用通用方法，按merchantId缓存）
            String merchantAddress = riderUserDao.selectMerchantAddressById(order.getMerchantId());
            if (!StringUtils.hasText(merchantAddress)) {
                return Result.error("订单关联的商家地址为空，无法计算配送距离");
            }
            String merchantLngLat = getMerchantLngLat(
                    order.getMerchantId().toString(),
                    merchantAddress,
                    true
            );

            // 5. 获取买家地址+经纬度（带Redis缓存）
            String buyerLngLat = getBuyerLngLatWithCache(order.getAddress());

            // 6. 计算距离
            String riderLngLat = dto.getRiderLng() + "," + dto.getRiderLat();
            double distanceRiderToMerchant = calculateActualDistance(riderLngLat, merchantLngLat);
            double distanceMerchantToBuyer = calculateActualDistance(merchantLngLat, buyerLngLat);
            BigDecimal totalMileage = new BigDecimal(distanceRiderToMerchant + distanceMerchantToBuyer)
                    .divide(M_TO_KM, 2, RoundingMode.HALF_UP);
            BigDecimal chargeMileage = new BigDecimal(distanceMerchantToBuyer)
                    .divide(M_TO_KM, 2, RoundingMode.HALF_UP);

            // 7. 费用计算
            TRiderRule riderRule = riderUserDao.selectLatestRiderRule();
            if (riderRule == null) {
                return Result.error("未配置配送规则，无法计算配送费");
            }
            boolean isDayTime = isDayTime(order.getOrderTime());
            BigDecimal baseFee = getBaseFeeByTime(riderRule, isDayTime);
            BigDecimal totalDeliveryFee = baseFee
                    .add(riderRule.getPerKmFee().multiply(chargeMileage))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal mileageFee = riderRule.getPerKmFee().multiply(chargeMileage).setScale(2, RoundingMode.HALF_UP);

            // ===== 核心修改：根据原订单状态更新不同的状态值 =====
            String newOrderStatus;
            String newRiderOrderStatus;
            if ("3".equals(originalOrderStatus)) {
                // 3状态订单：按原有逻辑更新为5（已接单）
                newOrderStatus = ORDER_STATUS_RECEIVED; // 5
                newRiderOrderStatus = RIDER_ORDER_STATUS; // 6
            } else {
                // 6状态订单：两个表都设置为6
                newOrderStatus = MEAL_FINISH_STATUS; // 6
                newRiderOrderStatus = MEAL_FINISH_STATUS; // 6
            }

            // 8. 更新订单状态
            int updateResult = riderUserDao.updateOrderStatusByOrderId(dto.getOrderId(), newOrderStatus);
            if (updateResult <= 0) {
                return Result.error("订单状态更新失败");
            }

            // 9. 插入骑手接单记录
            String orderTimeStr = order.getOrderTime().format(ORDER_TIME_FORMATTER);
            int insertResult = riderUserDao.insertRiderOrder(
                    rider.getRiderName(),
                    order.getServiceName(),
                    order.getOrderNum(),
                    order.getAddress(),
                    orderTimeStr,
                    order.getContactTel(),
                    rider.getTel(),
                    totalDeliveryFee,
                    newRiderOrderStatus, // 使用新的骑手订单状态
                    dto.getRiderId(),
                    totalMileage
            );
            if (insertResult <= 0) {
                throw new RuntimeException("接单记录插入失败，事务回滚");
            }

            // 补充时段信息返回
            String timeDesc = isDayTime ? "白天" : "黑夜";
            String statusDesc = "3".equals(originalOrderStatus) ? "待接单" : "待取货";
            return Result.success(String.format("接单成功",
                    statusDesc, timeDesc, totalMileage, totalDeliveryFee, baseFee, mileageFee));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("接单失败：" + e.getMessage());
        }
    }

    //骑手取货
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> takeOrderGoods(Integer riderId, Integer orderId) {
        // 1. 参数校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        try {
            // 2. 校验骑手是否存在
            Rider rider = riderUserDao.selectRiderById(riderId);
            if (rider == null || "1".equals(rider.getDelflag())) {
                return Result.error("骑手不存在或已被删除");
            }

            // 3. 根据订单ID查询t_order表的订单状态
            String orderStatus = riderUserDao.selectOrderStatusByOrderId(orderId);
            if (orderStatus == null) {
                return Result.error("该订单不存在");
            }

            // 4. 校验订单是否已完成出餐（orderStatus=6）
            if (!MEAL_FINISH_STATUS.equals(orderStatus)) {
                return Result.error("没有完成出餐不能取货");
            }

            // 5. 更新t_rider_order表的status为7
            int updateRiderOrderResult = riderUserDao.updateRiderOrderStatusByOrderId(orderId, TAKE_GOODS_STATUS);
            if (updateRiderOrderResult <= 0) {
                throw new RuntimeException("骑手订单状态更新失败");
            }

            // 6. 更新t_order表的orderStatus为7
            int updateOrderResult = riderUserDao.updateOrderStatusByOrderId(orderId, TAKE_GOODS_STATUS);
            if (updateOrderResult <= 0) {
                throw new RuntimeException("主订单状态更新失败");
            }

            return Result.success("取货成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("取货失败：" + e.getMessage());
        }
    }

    // 判断订单时间是否为白天
    private boolean isDayTime(LocalDateTime orderTime) {
        if (orderTime == null) {
            // 无下单时间默认按白天处理
            return true;
        }
        int hour = orderTime.getHour(); // 获取小时（0-23）
        // 白天：8:00 ≤ 小时 < 20:00；黑夜：20:00 ≤ 小时 < 8:00
        return hour >= DAY_START_HOUR && hour < DAY_END_HOUR;
    }

    //根据时段获取基础配送费
    private BigDecimal getBaseFeeByTime(TRiderRule riderRule, boolean isDayTime) {
        BigDecimal baseFee;
        if (isDayTime) {
            // 白天：使用dayFee
            baseFee = riderRule.getDayFee();
        } else {
            // 黑夜：优先使用nightFee，若为空/0则用dayFee兜底
            baseFee = riderRule.getNightFee() != null && riderRule.getNightFee().compareTo(BigDecimal.ZERO) > 0
                    ? riderRule.getNightFee()
                    : riderRule.getDayFee();
        }
        // 最终兜底：若基础费为空，设为0（避免空指针）
        if (baseFee == null) {
            baseFee = BigDecimal.ZERO;
        }
        return baseFee;
    }

    //买家经纬度缓存
    private String getBuyerLngLatWithCache(String buyerAddress) {
        String addressMd5 = MD5.create().digestHex(buyerAddress.trim());
        String cacheKey = REDIS_BUYER_LNG_LAT + addressMd5;
        Object cacheValue = redisUtil.getValue(cacheKey);
        if (cacheValue != null && StringUtils.hasText(cacheValue.toString())) {
            String[] lngLatArr = cacheValue.toString().split(",");
            if (lngLatArr.length == 2) {
                try {
                    Double.parseDouble(lngLatArr[0]);
                    Double.parseDouble(lngLatArr[1]);
                    return cacheValue.toString();
                } catch (NumberFormatException e) {
                    redisUtil.delKey(cacheKey);
                }
            }
        }
        // 首次调用（缓存未命中）时加延迟 ==========
        try {
            // 控制买家地址API调用频率（新环境首次调用密集时，避免限流）
            Thread.sleep(800); // 800毫秒延迟，可根据实际调整
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        String lngLat = getLngLatByAddress(buyerAddress);
        redisUtil.setValueEx(cacheKey, lngLat, CACHE_EXPIRE_SECONDS);
        return lngLat;
    }

    //地址转经纬度
    private String getLngLatByAddress(String address) {
        String geoUrl = "https://restapi.amap.com/v5/geocode/geo?address=" + address + "&output=JSON&key=" + amapKey;
        String geoResponse = HttpUtil.get(geoUrl);
        Map<String, Double> lngLatMap = distanceAndTime.getLngAndLat(geoResponse);
        if (lngLatMap == null || lngLatMap.get("lng") == null || lngLatMap.get("lat") == null) {
            throw new RuntimeException("地址转经纬度失败：" + address);
        }
        return lngLatMap.get("lng") + "," + lngLatMap.get("lat");
    }

    //计算实际骑行距离
    private double calculateActualDistance(String origin, String destination) {
        // 新增：重试次数配置
        int retryCount = 2; // 失败后重试2次
        int currentRetry = 0;

        while (currentRetry <= retryCount) {
            try {
                // 原有API调用逻辑（完全保留）
                Map<String, Object> params = new HashMap<>();
                params.put("origin", origin);
                params.put("destination", destination);
                params.put("key", amapKey);
                params.put("output", "JSON");

                String response = HttpUtil.get(AMAP_DIRECTION_URL, params);
                if (!StringUtils.hasText(response)) {
                    throw new RuntimeException("高德路径规划API调用失败，返回空结果");
                }

                JSONObject resultObj = JSON.parseObject(response);
                if (!"1".equals(resultObj.getString("status"))) {
                    String errInfo = resultObj.getString("info");
                    throw new RuntimeException("高德路径规划API调用失败：" + errInfo + "（起点：" + origin + "，终点：" + destination + "）");
                }

                JSONObject routeObj = resultObj.getJSONObject("route");
                if (routeObj == null) {
                    throw new RuntimeException("高德路径规划API解析失败：无route节点（起点：" + origin + "，终点：" + destination + "）");
                }

                double distance = routeObj.getJSONArray("paths")
                        .getJSONObject(0)
                        .getDoubleValue("distance");

                if (distance <= 0) {
                    throw new RuntimeException("计算实际配送距离失败，距离非法：" + distance + "米（起点：" + origin + "，终点：" + destination + "）");
                }
                return distance;

            } catch (Exception e) {
                currentRetry++;
                if (currentRetry > retryCount) {
                    // 重试耗尽：降级为直线距离计算（无需调用API）
                    System.out.println("【距离计算】重试" + retryCount + "次失败，降级为直线距离计算：" + e.getMessage());
                    try {
                        String[] originArr = origin.split(",");
                        String[] destArr = destination.split(",");
                        double lat1 = Double.parseDouble(originArr[1]);
                        double lng1 = Double.parseDouble(originArr[0]);
                        double lat2 = Double.parseDouble(destArr[1]);
                        double lng2 = Double.parseDouble(destArr[0]);
                        // 调用原有直线距离计算方法
                        return calculateDistance(lat1, lng1, lat2, lng2);
                    } catch (Exception ex) {
                        System.out.println("【距离计算】降级为直线距离也失败：" + ex.getMessage());
                        return 0;
                    }
                }

                // 重试前增加延迟（递增延迟：1s、2s）
                try {
                    Thread.sleep(1000 * currentRetry);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("【距离计算】第" + currentRetry + "次重试：" + e.getMessage());
            }
        }

        // 最终兜底：返回0（避免空值）
        return 0;
    }

    /**
     * 分页查询骑手status=6的订单，计算距离、时段费、收益差值
     */
    @Override
    public Result<IPage<RiderOrderDetailVO>> getRiderOrderStatus6(RiderOrderQueryDTO dto, String token) {
        // 1. 入参校验
        if (dto.getRiderId() == null || dto.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (dto.getRiderLng() == null || dto.getRiderLat() == null) {
            return Result.error("骑手经纬度不能为空");
        }
        if (dto.getRiderLng() < -180 || dto.getRiderLng() > 180) {
            return Result.error("经度范围必须在-180~180之间");
        }
        if (dto.getRiderLat() < -90 || dto.getRiderLat() > 90) {
            return Result.error("纬度范围必须在-90~90之间");
        }
        if (dto.getPageNum() == null || dto.getPageNum() < 1) {
            dto.setPageNum(1);
        }
        if (dto.getPageSize() == null || dto.getPageSize() < 1) {
            dto.setPageSize(10);
        }

        try {
            // 2. 分页查询基础数据
            Page<RiderOrderDetailVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
            IPage<RiderOrderDetailVO> orderPage = riderUserDao.selectRiderOrderByStatus6(page, dto.getRiderId());
            if (orderPage.getRecords().isEmpty()) {
                return Result.success(orderPage);
            }

            // 3. 查询配送规则（日/夜费）
            TRiderRule riderRule = riderUserDao.selectLatestRiderRule();
            if (riderRule == null) {
                return Result.error("未配置配送规则，请联系管理员");
            }

            // 4. 遍历补充字段：距离、时段费、收益差值
            for (RiderOrderDetailVO vo : orderPage.getRecords()) {
                // 4.1 计算骑手到商家的实际距离（非直线，km）
                BigDecimal distance = calculateRiderToMerchantDistance(
                        dto.getRiderLng(), dto.getRiderLat(), vo.getMerchantAddress()
                );
                vo.setDistance(distance);

                // 4.2 根据订单时间判断时段费（dayFee/nightFee）
                LocalDateTime orderTime = riderUserDao.selectOrderTimeByNum(vo.getRiderOrderNum());
                boolean isDayTime = isDayTime(orderTime);
                BigDecimal timeFee = getBaseFeeByTime(riderRule, isDayTime);
                vo.setTimeFee(timeFee);

                // 4.3 计算收益差值（riderProfit - timeFee，空值兜底0）
                BigDecimal riderProfit = vo.getRiderProfit() == null ? BigDecimal.ZERO : vo.getRiderProfit();
                BigDecimal profitDifference = riderProfit.subtract(timeFee).setScale(2, RoundingMode.HALF_UP);
                vo.setProfitDifference(profitDifference);
            }

            return Result.success(orderPage);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询骑手订单失败：" + e.getMessage());
        }
    }

    /**
     * 计算骑手到商家的实际距离（高德骑行路径，km）
     */
    private BigDecimal calculateRiderToMerchantDistance(Double riderLng, Double riderLat, String merchantAddress) {
        // 骑手经纬度字符串
        String riderLngLat = riderLng + "," + riderLat;

        // 商家经纬度（调用通用方法，按地址MD5缓存）
        String merchantLngLat = getMerchantLngLat(
                null,
                merchantAddress,
                false
        );

        // 调用高德骑行API计算实际距离（米）
        double distanceM = calculateActualDistance(riderLngLat, merchantLngLat);

        // 转换为公里，保留2位小数
        return new BigDecimal(distanceM)
                .divide(M_TO_KM, 2, RoundingMode.HALF_UP);
    }

    /**
     * 通用获取商家经纬度方法（带Redis缓存）
     * @param merchantId 商家ID（可为null，仅当useMerchantIdAsKey=true时必填）
     * @param merchantAddress 商家地址（必填）
     * @param useMerchantIdAsKey 是否按merchantId作为缓存Key（false则按地址MD5）
     * @return 经纬度字符串（格式：lng,lat）
     * @throws RuntimeException 地址转经纬度失败时抛出
     */
    private String getMerchantLngLat(String merchantId, String merchantAddress, boolean useMerchantIdAsKey) {
        // 1. 参数校验
        if (!StringUtils.hasText(merchantAddress)) {
            throw new RuntimeException("商家地址不能为空");
        }

        // 2. 构建缓存Key
        String cacheKey;
        if (useMerchantIdAsKey) {
            if (!StringUtils.hasText(merchantId)) {
                throw new RuntimeException("按merchantId缓存时，商家ID不能为空");
            }
            // ====================== 方案2 核心修改 ======================
            // 原来：REDIS_MERCHANT_LNG_LAT + merchantId
            // 现在：REDIS_MERCHANT_LNG_LAT + merchantId + "_" + 地址MD5
            // 地址一改，MD5就变，Key自动变，缓存自动刷新
            String addressMd5 = MD5.create().digestHex(merchantAddress.trim());
            cacheKey = REDIS_MERCHANT_LNG_LAT + merchantId + "_" + addressMd5;
        } else {
            String addressMd5 = MD5.create().digestHex(merchantAddress.trim());
            cacheKey = REDIS_MERCHANT_LNG_LAT + addressMd5;
        }

        // 3. 从缓存读取
        Object cacheValue = redisUtil.getValue(cacheKey);
        if (cacheValue != null && StringUtils.hasText(cacheValue.toString())) {
            String[] lngLatArr = cacheValue.toString().split(",");
            if (lngLatArr.length == 2) {
                try {
                    // 校验经纬度格式合法
                    Double.parseDouble(lngLatArr[0]);
                    Double.parseDouble(lngLatArr[1]);
                    return cacheValue.toString();
                } catch (NumberFormatException e) {
                    // 缓存格式错误，删除缓存
                    redisUtil.delKey(cacheKey);
                }
            }
        }

        // 4. 缓存未命中/格式错误，调用高德API
        String lngLat = getLngLatByAddress(merchantAddress);

        // 5. 存入缓存（30天过期）
        redisUtil.setValueEx(cacheKey, lngLat, CACHE_EXPIRE_SECONDS);

        return lngLat;
    }
    //查询骑手配送中的订单
    @Override
    public Result<IPage<RiderSendVO>> getRiderSend(RiderSendDTO dto, String token) {
        // 1. 入参校验
        if (dto.getRiderId() == null || dto.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (dto.getRiderLng() == null || dto.getRiderLat() == null) {
            return Result.error("骑手经纬度不能为空");
        }
        if (dto.getRiderLng() < -180 || dto.getRiderLng() > 180) {
            return Result.error("经度范围必须在-180~180之间");
        }
        if (dto.getRiderLat() < -90 || dto.getRiderLat() > 90) {
            return Result.error("纬度范围必须在-90~90之间");
        }
        if (dto.getPageNum() == null || dto.getPageNum() < 1) {
            dto.setPageNum(1);
        }
        if (dto.getPageSize() == null || dto.getPageSize() < 1) {
            dto.setPageSize(10);
        }

        try {
            // 2. 分页查询基础数据
            Page<RiderSendVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
            IPage<RiderSendVO> orderPage = riderUserDao.selectRiderSend(page, dto.getRiderId());
            if (orderPage.getRecords().isEmpty()) {
                return Result.success(orderPage);
            }

            // 3. 获取配送规则（dayFee/nightFee）
            TRiderRule riderRule = riderUserDao.selectLatestRiderRule();
            if (riderRule == null) {
                return Result.error("未配置配送规则，请联系管理员");
            }

            // 4. 处理每条记录的距离、时段费、差值计算
            for (RiderSendVO vo : orderPage.getRecords()) {
                // 4.1 买家地址转经纬度（带缓存）
                String buyerAddress = vo.getAddress();
                if (!StringUtils.hasText(buyerAddress)) {
                    vo.setDistance(BigDecimal.ZERO);
                    vo.setTimeFee(BigDecimal.ZERO);
                    vo.setFeeDifference(vo.getRiderProfit() != null ? vo.getRiderProfit() : BigDecimal.ZERO);
                    continue;
                }
                String buyerLngLat = getBuyerLngLatWithCache(buyerAddress);

                // 4.2 计算骑手到买家的实际骑行距离（km）
                String riderLngLat = dto.getRiderLng() + "," + dto.getRiderLat();
                double distanceMeter = 0;
                try {
                    distanceMeter = calculateActualDistance(riderLngLat, buyerLngLat);
                } catch (Exception e) {
                    distanceMeter = 0;
                }
                BigDecimal distanceKm = new BigDecimal(distanceMeter)
                        .divide(M_TO_KM, 2, RoundingMode.HALF_UP);
                vo.setDistance(distanceKm);

                // 4.3 解析订单时间，判断时段（白天/夜间）
                LocalDateTime orderTime = riderUserDao.selectOrderTimeByNum(vo.getRiderOrderNum());
                boolean isDayTime = isDayTime(orderTime);
                BigDecimal timeFee = getBaseFeeByTime(riderRule, isDayTime);
                vo.setTimeFee(timeFee);


                // 4.4 计算骑手收益 - 时段费
                BigDecimal riderProfit = vo.getRiderProfit() != null ? vo.getRiderProfit() : BigDecimal.ZERO;
                BigDecimal feeDifference = riderProfit.subtract(timeFee).setScale(2, RoundingMode.HALF_UP);
                vo.setFeeDifference(feeDifference);
            }

            return Result.success(orderPage);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询骑手status=7的订单失败：" + e.getMessage());
        }
    }
    //完成订单
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> completeDeliveryOrder(Integer riderId, Integer orderId, String token) {
        // 1. 入参校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        try {
            // 2. 校验骑手是否存在（未删除）
            Rider rider = riderUserDao.selectRiderById(riderId);
            if (rider == null || "1".equals(rider.getDelflag())) {
                return Result.error("骑手不存在或已被删除");
            }

            // 3. 校验骑手订单是否存在，且状态未完成
            Integer riderOrderCount = riderUserDao.countRiderOrderByOrderId(orderId);
            if (riderOrderCount == null || riderOrderCount == 0) {
                return Result.error("骑手订单不存在");
            }
            // 查询骑手订单的收益（riderProfit）
            BigDecimal riderProfit = riderUserDao.selectRiderProfitByOrderId(orderId);
            if (riderProfit == null) {
                return Result.error("骑手订单收益为空，无法完成订单");
            }

            // 4. 校验主订单是否存在，且状态未完成
            Order order = riderUserDao.selectOrderByOrderId(orderId, "0");
            if (order == null) {
                return Result.error("主订单不存在或已被删除");
            }
            // 校验订单状态（避免重复完成）
            if (ORDER_COMPLETE_STATUS.equals(order.getOrderStatus())) {
                return Result.error("该订单已完成，无需重复操作");
            }
            // 获取主订单的商家收益和商家ID
            BigDecimal merchantProfit = order.getMerchantProfit() == null ? BigDecimal.ZERO : order.getMerchantProfit();
            Integer merchantId = order.getMerchantId();
            if (merchantId == null) {
                return Result.error("订单未关联商家，无法完成收益结算");
            }

            // 5. 核心操作：更新数据库（事务保证原子性）
            // 5.1 更新骑手订单：状态改为4，完成时间设为当前时间
            int updateRiderOrder = riderUserDao.updateRiderOrderCompleteStatusByOrderId(orderId, RIDER_ORDER_COMPLETE_STATUS, LocalDateTime.now());
            if (updateRiderOrder <= 0) {
                throw new RuntimeException("骑手订单状态更新失败");
            }

            // 5.2 更新主订单：状态改为4
            int updateOrder = riderUserDao.updateOrderStatusByOrderId(orderId, ORDER_COMPLETE_STATUS);
            if (updateOrder <= 0) {
                throw new RuntimeException("主订单状态更新失败");
            }

            // 5.3 累加商家总收益（totalincome = 原有值 + merchantProfit，空值兜底0）
            int updateMerchantIncome = riderUserDao.addMerchantTotalIncome(merchantId, merchantProfit);
            if (updateMerchantIncome <= 0) {
                throw new RuntimeException("商家收益累加失败");
            }

            // 5.4 累加骑手余额（withdrawal = 原有值 + riderProfit，空值兜底0）
            int updateRiderWithdrawal = riderUserDao.addRiderWithdrawal(riderId, riderProfit);
            if (updateRiderWithdrawal <= 0) {
                throw new RuntimeException("骑手余额累加失败");
            }

            return Result.success("订单完成成功！");
        } catch (RuntimeException e) {
            e.printStackTrace();
            return Result.error("订单完成失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("订单完成失败：系统异常");
        }
    }
    //根据riderId查询骑手里程
    @Override
    public Result<BigDecimal> getRiderOrderMileage(Integer riderId, String token) {
        if(riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空,且必须为整数");
        }
        BigDecimal riderOrderMileages = riderUserDao.selectRiderOrderMileage(riderId);
        return Result.success(riderOrderMileages);
    }
    // 时间格式化器：月份+日期（1月16日）
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MM-dd");
    // 时间格式化器：时分（13:47）
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    @Override
    public Result<IPage<RiderCompletedOrderVO>> getRiderCompletedOrder(RiderCompletedOrderQueryDTO dto, String token) {
        // 1. 入参校验
        if (dto.getRiderId() == null || dto.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (dto.getPageNum() == null || dto.getPageNum() < 1) {
            dto.setPageNum(1);
        }
        if (dto.getPageSize() == null || dto.getPageSize() < 1) {
            dto.setPageSize(10);
        }

        try {
            // 2. 分页查询基础数据（关联t_rider_order和t_order）
            Page<RiderCompletedOrderVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
            IPage<RiderCompletedOrderVO> orderPage = riderUserDao.selectRiderCompletedOrder(page, dto.getRiderId());
            if (orderPage.getRecords().isEmpty()) {
                return Result.success(orderPage);
            }

            // 3. 查询最新配送规则（获取dayFee/nightFee）
            TRiderRule riderRule = riderUserDao.selectLatestRiderRule();
            if (riderRule == null) {
                return Result.error("未配置配送规则，请联系管理员");
            }

            // 4. 遍历处理每条记录：格式化时间、计算时段费和收益差值
            for (RiderCompletedOrderVO vo : orderPage.getRecords()) {
                // 4.1 格式化配送耗时描述（某月某日 开始时间-结束时间）
                vo.setDeliveryTimeDesc(formatDeliveryTime(vo.getRiderOrderNum()));

                // 4.2 根据订单时间判断时段费（dayFee/nightFee）
                LocalDateTime orderTime = riderUserDao.selectOrderTimeByNum(vo.getRiderOrderNum());
                boolean isDayTime = isDayTime(orderTime);
                BigDecimal timeFee = getBaseFeeByTime(riderRule, isDayTime);
                vo.setTimeFee(timeFee);

                // 4.3 计算收益差值（空值兜底0）
                BigDecimal riderProfit = vo.getRiderProfit() == null ? BigDecimal.ZERO : vo.getRiderProfit();
                BigDecimal profitDifference = riderProfit.subtract(timeFee).setScale(2, RoundingMode.HALF_UP);
                vo.setProfitDifference(profitDifference);
            }

            return Result.success(orderPage);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询骑手已完成订单失败：" + e.getMessage());
        }
    }

    /**
     * 格式化配送耗时
     */
    private String formatDeliveryTime(String orderNum) {
        // 4.1 查询订单的下单时间和完成时间
        Map<String, LocalDateTime> timeMap = riderUserDao.selectOrderCompleteTimeByNum(orderNum);
        LocalDateTime orderTime = timeMap.get("orderTime");
        LocalDateTime completeTime = timeMap.get("completeTime");
        // 空值处理
        if (orderTime == null || completeTime == null) {
            return "时间未知";
        }
        // 格式化
        String dateDesc = orderTime.format(DATE_FORMATTER);
        String startTime = orderTime.format(TIME_FORMATTER);
        String endTime = completeTime.format(TIME_FORMATTER);
        return String.format("%s %s-%s", dateDesc, startTime, endTime);
    }
    //查询骑手完成的订单的详情
    @Override
    public Result<RiderOrderDetailInfoVO> getRiderOrderDetailById(Integer riderOrderId, String token) {
        // 1. 参数校验
        if (riderOrderId == null || riderOrderId < 1) {
            return Result.error("骑手订单ID不能为空且必须为正整数");
        }

        try {
            // 2. 查询骑手订单基础信息
            RiderOrder riderOrder = riderUserDao.selectRiderOrderById(riderOrderId);
            if (riderOrder == null) {
                return Result.error("骑手订单不存在或已被删除");
            }

            // 3. 根据订单编号关联查询t_order表信息
            Order order = riderUserDao.selectOrderByOrderNum(riderOrder.getRiderOrderNum(), "0");
            if (order == null) {
                return Result.error("关联的主订单不存在或已被删除");
            }

            // 4. 查询最新配送规则
            TRiderRule riderRule = riderUserDao.selectLatestRiderRule();
            if (riderRule == null) {
                return Result.error("未配置配送规则，无法计算时段费");
            }

            // 5. 判断订单时段（白天/黑夜），获取对应时段费
            boolean isDayTime = isDayTime(riderOrder.getOrderTime());
            BigDecimal timeFee = getBaseFeeByTime(riderRule, isDayTime);

            // 6. 计算骑手收益差值（riderProfit - 时段费，空值兜底0）
            BigDecimal riderProfit = riderOrder.getRiderProfit() == null ? BigDecimal.ZERO : riderOrder.getRiderProfit();
            BigDecimal profitDifference = riderProfit.subtract(timeFee).setScale(2, RoundingMode.HALF_UP);

            RiderOrderDetailInfoVO vo = new RiderOrderDetailInfoVO();

            vo.setRiderOrderId(riderOrderId);
            vo.setAddress(riderOrder.getAddress());
            vo.setRiderName(riderOrder.getRiderName());
            vo.setRiderTel(riderOrder.getRiderTel());
            vo.setRiderOrderNum(riderOrder.getRiderOrderNum());
            vo.setCompleteTime(riderOrder.getCompleteTime());
            vo.setRiderProfit(riderProfit);
            vo.setOutUserName(order.getOutUserName());
            vo.setContactTel(order.getContactTel());
            vo.setServiceName(order.getServiceName());
            vo.setTimeFee(timeFee);
            vo.setProfitDifference(profitDifference);

            return Result.success(vo);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询骑手订单详情失败：" + e.getMessage());
        }
    }
    // 查询个人中心
    @Override
    public Result<RiderCenterVO> getRiderCenterInfo(Integer riderId, String token) {
        // 1. 参数校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 查询个人中心信息
        RiderCenterVO centerVO = riderUserDao.selectRiderCenterInfo(riderId);
        if (centerVO == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 3. 空值兜底（避免前端展示null）
        if (centerVO.getOrderCount() == null) {
            centerVO.setOrderCount(0);
        }
        if (centerVO.getMileage() == null) {
            centerVO.setMileage(BigDecimal.ZERO);
        }
        if (centerVO.getWithdrawal() == null) {
            centerVO.setWithdrawal(BigDecimal.ZERO);
        }

        return Result.success(centerVO);
    }
}