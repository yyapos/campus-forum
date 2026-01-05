package com.shenkong.service.impl;

import com.shenkong.dao.RiderUserDao;
import com.shenkong.dto.RiderApplyDTO;
import com.shenkong.dto.RiderImageDTO;
import com.shenkong.dto.RiderUpdateDTO;
import com.shenkong.entity.Rider;
import com.shenkong.service.RiderUserService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.PlatformVO;
import com.shenkong.vo.RiderInfoVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

@Service
public class RiderUserServiceImpl implements RiderUserService {
    @Autowired
    private RiderUserDao riderUserDao;
    @Autowired
    private FileUploadUtil fileUploadUtil; // 注入文件上传工具类
    @Override
    public Result<Rider> riderLogin(String tel, String pwd) {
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
        // 6. 登录成功，返回骑手信息
        return Result.success(rider);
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
    //根据riderId查询骑手信息
    @Override
    public Result<RiderInfoVO> getRiderInfoById(Integer riderId) {
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        RiderInfoVO riderInfoVO = riderUserDao.selectRiderInfoById(riderId);
        if (riderInfoVO == null) {
            return Result.error("骑手不存在或已被删除");
        }
        return Result.success(riderInfoVO);
    }
    //修改骑手信息
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> updateRiderInfo(RiderUpdateDTO updateDTO) {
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

        // 5. 组装更新参数（封装动态更新的字段）
        // 注：此处可新增一个内部DTO/Map，也可直接复用原DTO，新增riderAvatar字段
        // 临时方案：给RiderUpdateDTO新增riderAvatar字段（String类型），用于存储访问路径
        updateDTO.setRiderAvatar(riderAvatar); // 将生成的路径赋值到DTO

        // 6. 动态更新数据库（仅更新非空字段）
        int updateResult = riderUserDao.updateRiderInfo(updateDTO);
        if (updateResult <= 0) {
            return Result.error("修改失败（无字段需要更新或数据无变化）");
        }

        return Result.success("修改成功");
    }
    //根据riderId查询骑手余额
    @Override
    public Result<BigDecimal> getRiderWithdrawalById(Integer riderId) {
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 查询骑手余额（仅查未删除的骑手）
        BigDecimal withdrawal = riderUserDao.selectRiderWithdrawalById(riderId);
        if (withdrawal == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 3. 返回余额数据
        return Result.success(withdrawal);
    }
    //骑手提现申请
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> applyWithdrawal(RiderApplyDTO applyDTO) {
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

        // 3. 校验提现平台是否存在（t_platform表中存在）
        Integer platformCount = riderUserDao.countPlatformById(applyDTO.getPlatformId());
        if (platformCount == null || platformCount == 0) {
            return Result.error("提现平台不存在（仅支持微信等已配置平台）");
        }

        // 4. 查询骑手当前余额，并校验提现金额≤余额
        BigDecimal currentWithdrawal = riderUserDao.selectRiderWithdrawalById(applyDTO.getRiderId());
        if (currentWithdrawal == null) {
            return Result.error("骑手余额查询失败");
        }
        if (applyDTO.getApplyMoney().compareTo(currentWithdrawal) > 0) {
            return Result.error("提现金额超过当前余额，当前余额：" + currentWithdrawal + "元");
        }

        // 5. 组装提现申请数据（applyStatus默认1，withdrawalDate数据库自动生成）
        // 注：可新增RiderApply实体类，也可直接传DTO（Mapper中匹配字段即可）
        applyDTO.setApplyStatus("1"); // 默认提现审核状态1
        applyDTO.setWithdrawal(currentWithdrawal); // 申请时的骑手余额

        // 6. 插入t_rider_apply表
        int insertResult = riderUserDao.insertRiderApply(applyDTO);
        if (insertResult <= 0) {
            return Result.error("提现申请提交失败，请重试");
        }

        return Result.success("提现申请提交成功，待审核");
    }
    //查询所有提现平台
    @Override
    public Result<List<PlatformVO>> getWithdrawalPlatforms() {
        List<PlatformVO> platformList = riderUserDao.selectAllWithdrawalPlatforms();
        if (platformList == null || platformList.isEmpty()) {
            return Result.error("暂无可用的提现平台");
        }
        return Result.success(platformList);
    }
    //提现全部余额
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> applyAllWithdrawal(Integer riderId, Integer platformId) {
        // 1. 基础参数校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (platformId == null || platformId < 1) {
            return Result.error("提现平台ID不能为空且必须为正整数");
        }

        // 2. 校验骑手是否存在（未删除）
        Rider existRider = riderUserDao.selectRiderById(riderId);
        if (existRider == null) {
            return Result.error("骑手不存在或已被删除");
        }

        // 3. 校验提现平台是否存在
        Integer platformCount = riderUserDao.countPlatformById(platformId);
        if (platformCount == null || platformCount == 0) {
            return Result.error("提现平台不存在（仅支持微信等已配置平台）");
        }

        // 4. 查询骑手当前全部余额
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
        applyDTO.setApplyMoney(currentWithdrawal); // 提现金额=全部余额
        applyDTO.setPlatformId(platformId);
        applyDTO.setWithdrawal(currentWithdrawal); // 申请时的余额=全部余额
        applyDTO.setApplyStatus("1");

        // 6. 插入提现申请记录
        int insertResult = riderUserDao.insertRiderApply(applyDTO);
        if (insertResult <= 0) {
            return Result.error("全部余额提现申请提交失败，请重试");
        }

        return Result.success("全部余额提现申请提交成功，待审核（提现金额：" + currentWithdrawal + "元）");
    }
    //根据riderId查询订单数量
    @Override
    public Result<Integer> getRiderOrderCount(Integer riderId) {
        // 1. 参数合法性校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        // 2. 查询订单数量
        Integer orderCount = riderUserDao.selectRiderOrderCount(riderId);
        // 3. 返回订单数量
        return Result.success(orderCount);
    }
    //申请成为骑手
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> uploadRiderIdCard(RiderImageDTO imageDTO) {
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
        // 身份证校验：仅18位+不重复
        if (imageDTO.getIdCard().trim().length() != 18) {
            return Result.error("身份证号长度必须为18位");
        }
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
            // 2. 上传身份证正反面图片
            String frontImageUrl = fileUploadUtil.uploadAvatar(imageDTO.getFrontImage());
            String backImageUrl = fileUploadUtil.uploadAvatar(imageDTO.getBackImage());

            // 3. 插入t_rider_image记录（修复：仅传表中存在的字段）
            int frontInsert = riderUserDao.insertRiderImage(
                    imageDTO.getRiderId(),
                    1, // 正面
                    frontImageUrl
            );
            int backInsert = riderUserDao.insertRiderImage(
                    imageDTO.getRiderId(),
                    2, // 反面
                    backImageUrl
            );
            if (frontInsert <= 0 || backInsert <= 0) {
                throw new RuntimeException("身份证图片记录插入失败");
            }

            //更新t_rider表的riderName和idCard
            int nameIdCardUpdate = riderUserDao.updateRiderNameAndIdCard(
                    imageDTO.getRiderId(),
                    imageDTO.getRiderName(),
                    imageDTO.getIdCard().trim()
            );
            if (nameIdCardUpdate <= 0) {
                throw new RuntimeException("骑手姓名和身份证号更新失败");
            }

            // 4. 更新t_rider表的status为1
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
}