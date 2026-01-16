package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderDao;
import com.shenkong.entity.Rider;
import com.shenkong.entity.RiderOrder;
import com.shenkong.service.RiderService;
import com.shenkong.util.Result;
import com.shenkong.vo.RiderApplyVO;
import com.shenkong.vo.RiderListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class RiderServiceImpl implements RiderService {
    @Autowired
    private RiderDao riderDao;
    // 限定合法的审核状态值（避免传非法值）
    private static final List<String> VALID_STATUS = Arrays.asList("1", "2", "3");
    private static final String AUDIT_FAIL_STATUS = "3";
    // 已通过状态常量
    private static final String APPLY_STATUS_PASSED = "2";
    /**
     * 查询骑手列表（仅返回riderId/tel/身份证号/两张图片/statusName）
     */
    @Override
    public Result<IPage<RiderListVO>> getRiderWithBalancePage(Integer pageNum, Integer pageSize) {
        IPage<RiderListVO> page = new Page<>(pageNum, pageSize);
        IPage<RiderListVO> resultPage = riderDao.selectRiderWithBalance(page);
        return Result.success(resultPage);
    }

    /**
     * 根据姓名/手机号查询骑手列表（仅返回指定字段）
     */
    @Override
    public Result<IPage<RiderListVO>> getRiderWithBalanceByCondition(String riderName, String tel, Integer pageNum, Integer pageSize) {
        IPage<RiderListVO> page = new Page<>(pageNum, pageSize);
        IPage<RiderListVO> resultPage = riderDao.selectRiderWithBalanceByCondition(page, riderName, tel);
        boolean hasCondition = (riderName != null && !riderName.isEmpty())
                || (tel != null && !tel.isEmpty());
        if (hasCondition && resultPage.getRecords().isEmpty()) {
            return Result.error("暂无匹配的骑手信息");
        }
        return Result.success(resultPage);
    }
    /**
     * 新增骑手
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<?> addRider(Rider rider) {
        if (!StringUtils.hasText(rider.getRiderName())) {
            return Result.error("骑手姓名不能为空");
        }
        if (!StringUtils.hasText(rider.getTel())) {
            return Result.error("联系方式不能为空");
        }
        if (rider.getTel().length() != 11) {
            return Result.error("手机号必须为11位");
        }
        if (!StringUtils.hasText(rider.getPwd())) {
            rider.setPwd("123456"); // 初始默认密码
        }
        if (!StringUtils.hasText(rider.getStatus())) {
            rider.setStatus("1");
        }
        if (!StringUtils.hasText(rider.getDelflag())) {
            rider.setDelflag("0");
        }
        if (!StringUtils.hasText(rider.getRemark())) {
            rider.setRemark("--");
        }
        int insertCount = riderDao.insertRider(rider);
        return insertCount > 0 ? Result.success("骑手新增成功") : Result.error("骑手新增失败");
    }

    //查询审核通过（status=2）的骑手
    @Override
    public Result<IPage<Rider>> getAuditPassedRiderPage(Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 10 : pageSize;

        IPage<Rider> page = new Page<>(pageNum, pageSize);
        IPage<Rider> resultPage = riderDao.selectAuditPassedRider(page);

        if (resultPage.getRecords().isEmpty()) {
            return Result.error("暂无审核通过的骑手");
        }
        return Result.success(resultPage);
    }

    //根据姓名/手机号查询审核通过（status=2）的骑手
    @Override
    public Result<IPage<Rider>> getAuditPassedRiderByCondition(String riderName, String tel, Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 10 : pageSize;
        String riderNameTrim = (riderName == null) ? null : riderName.trim();
        String telTrim = (tel == null) ? null : tel.trim();
        riderNameTrim = riderNameTrim == "" ? null : riderNameTrim;
        telTrim = telTrim == "" ? null : telTrim;
        IPage<Rider> page = new Page<>(pageNum, pageSize);
        IPage<Rider> resultPage = riderDao.selectAuditPassedRiderByCondition(page, riderNameTrim, telTrim);
        boolean hasCondition = (riderNameTrim != null) || (telTrim != null);
        if (resultPage.getRecords().isEmpty()) {
            if (hasCondition) {
                return Result.error("暂无匹配的审核通过骑手");
            } else {
                return Result.success(resultPage);
            }
        }
        return Result.success(resultPage);
    }
    //修改骑手审核状态
    @Override
    public Result<?> updateRiderStatus(Integer riderId, String status, String remark) {
        // 1. 参数非空校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(status)) {
            return Result.error("审核状态不能为空");
        }

        // 2. 状态值合法性校验
        if (!VALID_STATUS.contains(status)) {
            return Result.error("审核状态值非法，仅支持：1=待审核/2=审核通过/3=审核失败");
        }

        // 3. 审核失败时，强制校验备注
        if (AUDIT_FAIL_STATUS.equals(status)) {
            if (!StringUtils.hasText(remark)) {
                return Result.error("审核失败时，备注信息不能为空，请填写失败原因！");
            }
            if ("--".equals(remark.trim())) {
                return Result.error("备注不能为默认的'--'，请填写具体的审核失败原因！");
            }
        }

        // 4. 执行更新
        int updateCount = riderDao.updateRiderStatus(riderId, status, remark);

        // 5. 返回结果
        if (updateCount > 0) {
            String statusDesc = "1".equals(status) ? "待审核" : "2".equals(status) ? "审核通过" : "审核失败";
            return Result.success("骑手审核状态修改为：" + statusDesc);
        } else {
            return Result.error("修改失败，骑手ID不存在或已删除");
        }
    }

    /**
     * 提现审批核心方法（事务保障+余额反推）
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> auditApply(Map<String, Object> paramMap) {
        Integer riderApplyId = null;
        String auditStatus = null;
        try {
            riderApplyId = Integer.parseInt(paramMap.get("riderApplyId").toString());
            auditStatus = paramMap.get("auditStatus").toString();
        } catch (Exception e) {
            return Result.error("参数格式错误：riderApplyId必须为整数，auditStatus必须为字符串");
        }

        if (riderApplyId == null || riderApplyId < 1) {
            return Result.error("提现记录ID不能为空且为正整数");
        }
        if (auditStatus == null || !VALID_STATUS.contains(auditStatus)) {
            return Result.error("审批状态非法，仅支持：1=待审批/2=审核通过/3=审核失败");
        }
        Integer existCount = riderDao.checkApplyExist(riderApplyId);
        if (existCount == 0) {
            return Result.error("提现记录不存在或已删除");
        }

        //校验该记录是否已审核通过（核心）
        String currentStatus = riderDao.getCurrentApplyStatus(riderApplyId);
        if (APPLY_STATUS_PASSED.equals(currentStatus)) {
            return Result.error("审批失败：该提现记录（riderApplyId=" + riderApplyId + "）已审核通过，不允许重复审批");
        }
        if ("3".equals(currentStatus)) {
            return Result.error("审批失败：该提现记录（riderApplyId=" + riderApplyId + "）已审核失败，不允许重复审批");
        }

        //获取基础数据
        Integer riderId = riderDao.getRiderIdByApplyId(riderApplyId);
        BigDecimal applyMoney = riderDao.getApplyMoneyByApplyId(riderApplyId);
        BigDecimal applyWithdrawal = riderDao.getApplyWithdrawalByApplyId(riderApplyId);
        if (riderId == null || applyMoney == null || applyWithdrawal == null) {
            return Result.error("提现记录信息异常，无法审批");
        }

        //审核通过时的逻辑
        if (APPLY_STATUS_PASSED.equals(auditStatus)) {
            // 查询该申请提交后已通过的提现总额
            BigDecimal passedAfterApply = riderDao.getPassedApplyAfterThis(riderId, riderApplyId);
            // 基于申请时余额快照校验
            BigDecimal availableBalance = applyWithdrawal.subtract(passedAfterApply);
            if (availableBalance.compareTo(applyMoney) < 0) {
                return Result.error(String.format(
                        "审批失败：该申请提交后，后续提现已消耗余额（申请时余额：%s，后续已提现：%s，本次提现：%s）",
                        applyWithdrawal, passedAfterApply, applyMoney
                ));
            }

            // 更新实时余额
            BigDecimal currentRealWithdrawal = riderDao.getRiderRealWithdrawal(riderId);
            BigDecimal newWithdrawal = currentRealWithdrawal.subtract(applyMoney);
            if (newWithdrawal.compareTo(BigDecimal.ZERO) < 0) {
                return Result.error("审批失败：累计提现金额超过骑手总余额，最终余额为负");
            }

            int updateCount = riderDao.updateRiderRealWithdrawal(riderId, newWithdrawal);
            if (updateCount == 0) {
                return Result.error("审批失败：更新骑手余额失败");
            }
        }

        int statusUpdateCount = riderDao.updateApplyStatus(riderApplyId, auditStatus);
        if (statusUpdateCount == 0) {
            return Result.error("审批失败：更新提现状态失败");
        }

        String statusDesc = "1".equals(auditStatus) ? "待审批" : (APPLY_STATUS_PASSED.equals(auditStatus) ? "审核通过" : "审核失败");
        return Result.success("提现记录审批完成，状态：" + statusDesc);
    }
    //删除骑手（逻辑删除）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteRider(Integer riderId) {
        // 1. 参数非空校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 校验骑手是否存在（未删除）
        Integer existCount = riderDao.checkRiderExists(riderId);
        if (existCount == null || existCount == 0) {
            return Result.error("删除失败：骑手ID不存在或已被删除");
        }

        // 3. 执行逻辑删除（修改delflag为1）
        int deleteCount = riderDao.deleteRider(riderId);

        // 4. 返回结果
        if (deleteCount > 0) {
            return Result.success("骑手删除成功");
        } else {
            return Result.error("骑手删除失败，请重试");
        }
    }
    //修改骑手信息
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateRiderInfo(Rider rider) {
        // 1. 核心参数校验：riderId必须传且合法
        if (rider.getRiderId() == null || rider.getRiderId() < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 校验骑手是否存在（未删除）
        Integer existCount = riderDao.checkRiderExists(rider.getRiderId());
        if (existCount == null || existCount == 0) {
            return Result.error("骑手ID不存在或已被删除，无法修改");
        }

        // 3. 校验手机号（如果传了手机号，需验证格式）
        if (StringUtils.hasText(rider.getTel())) {
            if (rider.getTel().length() != 11) {
                return Result.error("手机号必须为11位数字");
            }
            // 可选：校验手机号是否为纯数字（避免字母/符号）
            if (!rider.getTel().matches("^[0-9]{11}$")) {
                return Result.error("手机号只能包含数字");
            }
        }

        // 4. 执行动态更新（只更新有值的字段）
        int updateCount = riderDao.updateRiderInfo(rider);

        // 5. 返回结果
        if (updateCount > 0) {
            return Result.success("骑手信息修改成功");
        } else {
            return Result.error("骑手信息修改失败（无字段需要更新或数据无变化）");
        }
    }
    //根据骑手ID查询骑手详细信息
    @Override
    public Result<Rider> getRiderById(Integer riderId) {
        // 1. 参数非空/合法性校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }

        // 2. 校验骑手是否存在（未删除）
        Integer existCount = riderDao.checkRiderExists(riderId);
        if (existCount == null || existCount == 0) {
            return Result.error("骑手ID不存在或已被删除");
        }

        // 3. 查询骑手详细信息
        Rider rider = riderDao.selectRiderById(riderId);
        if (rider == null) {
            return Result.error("骑手信息查询失败");
        }

        // 4. 返回结果
        return Result.success(rider);
    }
}
