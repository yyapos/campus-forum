package com.shenkong.service.impl;

import cn.hutool.http.HttpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderUserDao;
import com.shenkong.dto.*;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.Rider;
import com.shenkong.entity.RiderNotice;
import com.shenkong.entity.TRiderRule;
import com.shenkong.service.RiderUserService;
import com.shenkong.util.*;
import com.shenkong.vo.PlatformVO;
import com.shenkong.vo.RiderInfoVO;
import com.shenkong.vo.RiderLoginVO;
import com.shenkong.vo.RiderNearbyOrderVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
    @Value("${amap.key}")
    private String amapKey;
    // Redis KEY前缀
    private static final String REDIS_ORDER_ESTIMATE = "ORDER_ESTIMATE:";
    //商家经纬度缓存前缀
    private static final String REDIS_MERCHANT_LNG_LAT = "MERCHANT_LNG_LAT:";
    // 30天过期时间
    private static final int MERCHANT_LNG_LAT_EXPIRE = 2592000;
    // 10公里（米）
    private static final int MAX_DISTANCE = 10000;
    // 白天时段（8:00-20:00）
    private static final int DAY_START = 8;
    private static final int DAY_END = 20;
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
        // 4. 校验审核状态（仅审核通过的骑手可登录）
        if (!"2".equals(rider.getStatus())) {
            String statusDesc = "1".equals(rider.getStatus()) ? "待审核" : "审核失败";
            return Result.error("账号未激活：" + statusDesc + "，无法登录");
        }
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
        loginVO.setStatusName("2".equals(rider.getStatus()) ? "审核通过" : "未知状态");
        loginVO.setToken(token);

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
        rider.setRiderAvatar("/images/partners/user.png");
        rider.setStatus("0"); // 默认状态0
        rider.setDelflag("0"); // 新增：显式设置未删除，避免null

        // 6. 插入数据库
        int insertResult = riderUserDao.insertRider(rider);
        if (insertResult <= 0) {
            return Result.error("注册失败，请重试");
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

        // 4. 处理头像上传（核心：调用工具类，生成访问路径）
        String riderAvatar = null;
        try {
            // 工具类逻辑：传空文件→返回默认头像；传有效文件→返回访问路径；格式错误→抛异常
            riderAvatar = fileUploadUtil.uploadAvatar(updateDTO.getAvatarFile());
        } catch (IllegalArgumentException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("头像上传失败：文件保存异常，请重试");
        }

        // 5. 组装更新参数
        updateDTO.setRiderAvatar(riderAvatar);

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
            return Result.error("提现平台不存在（仅支持微信等已配置平台）");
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

        return Result.success("全部余额提现申请提交成功，待审核（提现金额：" + currentWithdrawal + "元）");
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
        // 身份证唯一性校验
        Integer repeatCount = riderUserDao.countRiderByCardId(imageDTO.getIdCard().trim(), imageDTO.getRiderId());
        if (repeatCount != null && repeatCount > 0) {
            return Result.error("该身份证号已被其他骑手使用，无法重复提交");
        }
        // 图片校验
        if (imageDTO.getFrontImage() == null || imageDTO.getFrontImage().isEmpty()) {
            return Result.error("身份证正面图片不能为空");
        }
        if (imageDTO.getBackImage() == null || imageDTO.getBackImage().isEmpty()) {
            return Result.error("身份证反面图片不能为空");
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

            // 5. 更新审核状态为1
            int statusUpdate = riderUserDao.updateRiderStatus(imageDTO.getRiderId(), "1");
            if (statusUpdate <= 0) {
                throw new RuntimeException("骑手审核状态更新失败");
            }
            // 6.设置remark默认值为--
            int remarkUpdate = riderUserDao.updateRiderRemark(imageDTO.getRiderId(), "--");
            if (remarkUpdate <= 0) {
                throw new RuntimeException("骑手备注更新失败");
            }
            return Result.success("申请成功");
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

            // 3. 筛选10公里内的商家
            List<Integer> nearbyMerchantIds = new ArrayList<>();
            for (Merchant merchant : allMerchant) {
                if (!StringUtils.hasText(merchant.getAddress())) {
                    continue;
                }

                Map<String, Double> merchantLngLat = null;
                String merchantCacheKey = REDIS_MERCHANT_LNG_LAT + merchant.getMerchantId();
                // 第一步：从 Redis 读取缓存（String 类型，格式：lng,lat）
                Object cacheValue = redisUtil.getValue(merchantCacheKey);
                if (cacheValue != null && StringUtils.hasText(cacheValue.toString())) {
                    // 缓存命中，拆分经纬度字符串
                    String[] lngLatArr = cacheValue.toString().split(",");
                    // 校验格式（必须是 经度,纬度 两个值）
                    if (lngLatArr.length == 2) {
                        try {
                            Double lng = Double.parseDouble(lngLatArr[0]);
                            Double lat = Double.parseDouble(lngLatArr[1]);
                            merchantLngLat = new HashMap<>();
                            merchantLngLat.put("lng", lng);
                            merchantLngLat.put("lat", lat);
                        } catch (NumberFormatException e) {
                            // 解析失败，视为缓存无效，后续重新调用高德 API
                            merchantLngLat = null;
                        }
                    }
                }

                // 第二步：缓存未命中/解析失败 → 调用高德 API
                if (merchantLngLat == null) {
                    String geoUrl = "https://restapi.amap.com/v3/geocode/geo?address=" + merchant.getAddress() + "&output=JSON&key=" + amapKey;
                    String geoResponse = HttpUtil.get(geoUrl);
                    merchantLngLat = distanceAndTime.getLngAndLat(geoResponse);

                    // 解析成功 → 存入 Redis（String 类型，30天过期）
                    if (merchantLngLat != null && merchantLngLat.get("lng") != null && merchantLngLat.get("lat") != null) {
                        // 拼接为 "lng,lat" 格式
                        String lngLatStr = merchantLngLat.get("lng") + "," + merchantLngLat.get("lat");
                        // 存入 Redis 并设置 30 天过期
                        redisUtil.setValueEx(merchantCacheKey, lngLatStr, MERCHANT_LNG_LAT_EXPIRE);
                    } else {
                        // 解析失败，跳过该商家
                        continue;
                    }
                }

                // 计算骑手与商家的直线距离（米）
                double distance = calculateDistance(
                        dto.getRiderLat(), dto.getRiderLng(),
                        merchantLngLat.get("lat"), merchantLngLat.get("lng")
                );

                // 筛选10公里内商家
                if (distance <= MAX_DISTANCE) {
                    nearbyMerchantIds.add(merchant.getMerchantId());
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
}