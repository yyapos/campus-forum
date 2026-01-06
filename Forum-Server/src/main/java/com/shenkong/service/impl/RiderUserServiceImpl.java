package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderUserDao;
import com.shenkong.dto.RiderApplyDTO;
import com.shenkong.dto.RiderImageDTO;
import com.shenkong.dto.RiderNoticeDTO;
import com.shenkong.dto.RiderUpdateDTO;
import com.shenkong.entity.Rider;
import com.shenkong.entity.RiderNotice;
import com.shenkong.service.RiderUserService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.PlatformVO;
import com.shenkong.vo.RiderInfoVO;
import com.shenkong.vo.RiderLoginVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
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

    // Token 前缀（Redis 存储有效 Token）
    private static final String REDIS_TOKEN_PREFIX = "rider:token:";
    // Token 黑名单前缀（Redis 存储已退出的 Token）
    private static final String REDIS_TOKEN_BLACKLIST_PREFIX = "rider:token:blacklist:";
    // 新增：通知类型映射（数字→中文）
    private static final Map<Integer, String> NOTICE_TYPE_MAP = new HashMap<>();
    static {
        NOTICE_TYPE_MAP.put(1, "系统通知");
        NOTICE_TYPE_MAP.put(2, "订单通知");
        NOTICE_TYPE_MAP.put(3, "提现通知");
    }
    /**
     * Token 校验工具方法（所有需权限接口共用）
     */
    private Integer checkTokenValid(String token) {
        // 1. Token 非空校验
        if (!StringUtils.hasText(token)) {
            return null;
        }
        // 2. JWT 有效性校验
        if (!jwtHelper.verify(token)) {
            return null;
        }
        // 3. 校验是否在黑名单
        if (redisUtil.containsKey(REDIS_TOKEN_BLACKLIST_PREFIX + token)) {
            return null;
        }
        // 4. 校验是否为有效登录 Token
        if (!redisUtil.containsKey(REDIS_TOKEN_PREFIX + token)) {
            return null;
        }
        // 5. 获取 Token 中的骑手 ID
        return jwtHelper.extractUserId(token);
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
        // 1. 基础参数校验
        if (!StringUtils.hasText(tel)) {
            return Result.error("手机号不能为空");
        }
        if (!StringUtils.hasText(pwd)) {
            return Result.error("密码不能为空");
        }
        if (!StringUtils.hasText(confirmPwd)) {
            return Result.error("确认密码不能为空");
        }

        // 2. 手机号格式校验（11位数字）
        if (tel.length() != 11 || !tel.matches("^[0-9]{11}$")) {
            return Result.error("手机号格式错误，必须为11位数字");
        }

        // 3. 密码一致性校验
        if (!pwd.equals(confirmPwd)) {
            return Result.error("两次输入的密码不一致，请重新输入");
        }

        // 4. 手机号唯一性校验（避免重复注册）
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
        rider.setRiderAvatar("/images/partners/user.png"); // 默认头像
        rider.setStatus("0"); // 默认状态0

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
        // 1. Token 非空校验
        if (!StringUtils.hasText(token)) {
            return Result.error("Token不能为空");
        }

        // 2. JWT 有效性校验
        if (!jwtHelper.verify(token)) {
            return Result.error("Token无效或已过期");
        }

        // 3. 校验是否为有效登录 Token
        String validTokenKey = REDIS_TOKEN_PREFIX + token;
        if (!redisUtil.containsKey(validTokenKey)) {
            return Result.error("Token不存在，可能已退出登录");
        }

        // 4. 计算 Token 剩余有效期，加入黑名单
        long remainSeconds = (jwtHelper.extractExpiration(token).getTime() - System.currentTimeMillis()) / 1000;
        if (remainSeconds > 0) {
            redisUtil.setValueEx(REDIS_TOKEN_BLACKLIST_PREFIX + token, "1", remainSeconds);
        } else {
            redisUtil.setValue(REDIS_TOKEN_BLACKLIST_PREFIX + token, "1");
        }

        // 5. 删除有效 Token 记录
        redisUtil.delKey(validTokenKey);

        return Result.success("退出登录成功");
    }

    // 根据riderId查询骑手信息
    @Override
    public Result<RiderInfoVO> getRiderInfoById(Integer riderId, String token) {
        // 1. Token 校验
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(riderId)) {
            return Result.error("Token无效或无权操作");
        }

        // 2. 骑手 ID 校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 3. 查询骑手信息
        RiderInfoVO riderInfoVO = riderUserDao.selectRiderInfoById(riderId);
        if (riderInfoVO == null) {
            return Result.error("骑手不存在或已被删除");
        }

        return Result.success(riderInfoVO);
    }

    // 修改骑手信息（需 Token 校验）
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> updateRiderInfo(RiderUpdateDTO updateDTO, String token) {
        // 1. Token 校验
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(updateDTO.getRiderId())) {
            return Result.error("Token无效或无权操作");
        }

        // 2. 必传参数校验：riderId
        if (updateDTO.getRiderId() == null || updateDTO.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 3. 校验骑手是否存在（未删除）
        Rider existRider = riderUserDao.selectRiderById(updateDTO.getRiderId());
        if (existRider == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 4. 可选参数校验：若修改tel，校验格式+唯一性
        if (StringUtils.hasText(updateDTO.getTel())) {
            // 4.1 手机号格式校验
            if (updateDTO.getTel().length() != 11 || !updateDTO.getTel().matches("^[0-9]{11}$")) {
                return Result.error("手机号格式错误，必须为11位数字");
            }
            // 4.2 手机号唯一性校验（排除当前骑手）
            Rider telExistRider = riderUserDao.selectRiderByTel(updateDTO.getTel());
            if (telExistRider != null && !telExistRider.getRiderId().equals(updateDTO.getRiderId())) {
                return Result.error("该手机号已被其他骑手注册，无法修改");
            }
        }

        // 5. 处理头像上传（核心：调用工具类，生成访问路径）
        String riderAvatar = null;
        try {
            // 工具类逻辑：传空文件→返回默认头像；传有效文件→返回访问路径；格式错误→抛异常
            riderAvatar = fileUploadUtil.uploadAvatar(updateDTO.getAvatarFile());
        } catch (IllegalArgumentException e) {
            return Result.error("头像上传失败：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("头像上传失败：文件保存异常，请重试");
        }

        // 6. 组装更新参数
        updateDTO.setRiderAvatar(riderAvatar);

        // 7. 动态更新数据库（仅更新非空字段）
        int updateResult = riderUserDao.updateRiderInfo(updateDTO);
        if (updateResult <= 0) {
            return Result.error("修改失败（无字段需要更新或数据无变化）");
        }

        return Result.success("修改成功");
    }

    // 根据riderId查询骑手余额
    @Override
    public Result<BigDecimal> getRiderWithdrawalById(Integer riderId, String token) {
        // 1. Token 校验
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(riderId)) {
            return Result.error("Token无效或无权操作");
        }

        // 2. 骑手 ID 校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 3. 查询骑手余额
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
        // 1. Token 校验
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(applyDTO.getRiderId())) {
            return Result.error("Token无效或无权操作");
        }

        // 2. 必传参数校验
        if (applyDTO.getRiderId() == null || applyDTO.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (applyDTO.getApplyMoney() == null || applyDTO.getApplyMoney().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("提现金额必须大于0");
        }
        if (applyDTO.getPlatformId() == null || applyDTO.getPlatformId() < 1) {
            return Result.error("提现平台ID不能为空且必须为正整数");
        }

        // 3. 校验骑手是否存在（未删除）
        Rider existRider = riderUserDao.selectRiderById(applyDTO.getRiderId());
        if (existRider == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 4. 校验提现平台是否存在
        Integer platformCount = riderUserDao.countPlatformById(applyDTO.getPlatformId());
        if (platformCount == null || platformCount == 0) {
            return Result.error("提现平台不存在（仅支持微信等已配置平台）");
        }

        // 5. 校验提现金额≤余额
        BigDecimal currentWithdrawal = riderUserDao.selectRiderWithdrawalById(applyDTO.getRiderId());
        if (currentWithdrawal == null) {
            return Result.error("骑手余额查询失败");
        }
        if (applyDTO.getApplyMoney().compareTo(currentWithdrawal) > 0) {
            return Result.error("提现金额超过当前余额，当前余额：" + currentWithdrawal + "元");
        }

        // 6. 组装提现申请数据
        applyDTO.setApplyStatus("1");
        applyDTO.setWithdrawal(currentWithdrawal);

        // 7. 插入提现申请记录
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
        // 1. Token 校验
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(riderId)) {
            return Result.error("Token无效或无权操作");
        }

        // 2. 基础参数校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (platformId == null || platformId < 1) {
            return Result.error("提现平台ID不能为空且必须为正整数");
        }

        // 3. 校验骑手是否存在
        Rider existRider = riderUserDao.selectRiderById(riderId);
        if (existRider == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 4. 校验提现平台是否存在
        Integer platformCount = riderUserDao.countPlatformById(platformId);
        if (platformCount == null || platformCount == 0) {
            return Result.error("提现平台不存在（仅支持微信等已配置平台）");
        }

        // 5. 查询骑手全部余额
        BigDecimal currentWithdrawal = riderUserDao.selectRiderWithdrawalById(riderId);
        if (currentWithdrawal == null) {
            return Result.error("骑手余额查询失败");
        }
        if (currentWithdrawal.compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("当前余额为0，无需提现");
        }

        // 6. 组装提现申请DTO
        RiderApplyDTO applyDTO = new RiderApplyDTO();
        applyDTO.setRiderId(riderId);
        applyDTO.setApplyMoney(currentWithdrawal);
        applyDTO.setPlatformId(platformId);
        applyDTO.setWithdrawal(currentWithdrawal);
        applyDTO.setApplyStatus("1");

        // 7. 插入提现申请记录
        int insertResult = riderUserDao.insertRiderApply(applyDTO);
        if (insertResult <= 0) {
            return Result.error("全部余额提现申请提交失败，请重试");
        }

        return Result.success("全部余额提现申请提交成功，待审核（提现金额：" + currentWithdrawal + "元）");
    }

    // 根据riderId查询订单数量
    @Override
    public Result<Integer> getRiderOrderCount(Integer riderId, String token) {
        // 1. Token 校验
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(riderId)) {
            return Result.error("Token无效或无权操作");
        }

        // 2. 骑手 ID 校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 3. 查询订单数量
        Integer orderCount = riderUserDao.selectRiderOrderCount(riderId);

        return Result.success(orderCount);
    }

    // 申请成为骑手
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> uploadRiderIdCard(RiderImageDTO imageDTO, String token) {
        // 1. Token 校验
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(imageDTO.getRiderId())) {
            return Result.error("Token无效或无权操作");
        }

        // 2. 基础参数校验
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
            // 3. 上传身份证图片
            String frontImageUrl = fileUploadUtil.uploadAvatar(imageDTO.getFrontImage());
            String backImageUrl = fileUploadUtil.uploadAvatar(imageDTO.getBackImage());

            // 4. 插入图片记录
            int frontInsert = riderUserDao.insertRiderImage(imageDTO.getRiderId(), 1, frontImageUrl);
            int backInsert = riderUserDao.insertRiderImage(imageDTO.getRiderId(), 2, backImageUrl);
            if (frontInsert <= 0 || backInsert <= 0) {
                throw new RuntimeException("身份证图片记录插入失败");
            }

            // 5. 更新骑手姓名和身份证号
            int nameIdCardUpdate = riderUserDao.updateRiderNameAndIdCard(
                    imageDTO.getRiderId(), imageDTO.getRiderName(), imageDTO.getIdCard().trim()
            );
            if (nameIdCardUpdate <= 0) {
                throw new RuntimeException("骑手姓名和身份证号更新失败");
            }

            // 6. 更新审核状态为1
            int statusUpdate = riderUserDao.updateRiderStatus(imageDTO.getRiderId(), "1");
            if (statusUpdate <= 0) {
                throw new RuntimeException("骑手审核状态更新失败");
            }

            return Result.success("申请成功");
        } catch (IllegalArgumentException e) {
            return Result.error("图片上传失败：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("身份证图片上传失败：" + e.getMessage());
        }
    }
    //查询信息列表
    @Override
    public Result<IPage<RiderNoticeDTO>> getNoticeListByRiderId(Integer riderId, Integer pageNum, Integer pageSize, String token) {
        // 1. 复用现有Token校验逻辑
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null || !validRiderId.equals(riderId)) {
            return Result.error("Token无效或无权查看该骑手通知");
        }

        // 2. 参数校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        // 3. 构造分页对象（MyBatis-Plus IPage）
        Page<RiderNotice> noticePage = new Page<>(pageNum, pageSize);
        // 4. 调用DAO分页查询
        IPage<RiderNotice> resultPage = riderUserDao.selectNoticeListByRiderId(noticePage, riderId);

        // 5. 转换为返回DTO（补充通知类型中文名称）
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

    @Override
    public Result<RiderNoticeDTO> getNoticeById(Integer noticeId, String token) {
        // 1. Token有效性校验（无需校验骑手ID，仅校验Token合法）
        Integer validRiderId = checkTokenValid(token);
        if (validRiderId == null) {
            return Result.error("Token无效或已过期");
        }

        // 2. 参数校验
        if (noticeId == null || noticeId < 1) {
            return Result.error("通知ID不能为空且必须为正整数");
        }

        // 3. 调用DAO查询单条通知
        RiderNotice notice = riderUserDao.selectNoticeById(noticeId);
        if (notice == null) {
            return Result.error("通知不存在或已删除");
        }

        // 4. 校验当前骑手是否有权查看该通知（仅通知所属骑手可看）
        if (!validRiderId.equals(notice.getRiderId())) {
            return Result.error("无权查看该通知");
        }

        // 5. 转换为DTO
        RiderNoticeDTO dto = new RiderNoticeDTO();
        BeanUtils.copyProperties(notice, dto);
        dto.setNoticeTypeName(NOTICE_TYPE_MAP.getOrDefault(notice.getNoticeType(), "未知通知"));

        return Result.success(dto);
    }
}