package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shenkong.dao.StaffAuditDao;
import com.shenkong.dto.StaffAuditDTO;
import com.shenkong.entity.StaffAudit;
import com.shenkong.service.StaffAuditService;
import com.shenkong.util.Result;
import com.shenkong.vo.StaffSchoolVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StaffAuditServiceImpl implements StaffAuditService {

    @Autowired
    private StaffAuditDao staffAuditDao;

    /**
     * 添加服务人员审核信息
     *
     * @param staffAuditDTO 服务人员审核信息
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addStaffAudit(StaffAuditDTO staffAuditDTO) {
        Integer outUserId = staffAuditDTO.getOutUserId();
        Integer currentSchoolId = staffAuditDTO.getCurrentSchoolId();

        // 1. 幂等性校验：查询用户当前是否已是该校区的服务人员
        // 只有当用户已经是服务人员(type=2)且已绑定该校区时才拦截
        Integer userType = this.staffAuditDao.selectOutUser(outUserId);
        List<Integer> existingSchools = this.staffAuditDao.selectSchoolLists(outUserId);

        if (userType != null && userType == 2 &&
                existingSchools != null && existingSchools.contains(currentSchoolId)) {
            return Result.error("您已是该校区的服务人员，无需重复申请");
        }
        // 查询该用户针对该校区是否有“未审核(status='1')”的记录
        String currentStatus = this.staffAuditDao.getAuditStatus(outUserId, currentSchoolId);
        if ("1".equals(currentStatus)) {
            return Result.error("您已提交过申请，请耐心等待管理员审核，不要重复提交");
        }
        // 2. 封装申请信息到 StaffAudit 实体类
        StaffAudit staffAudit = StaffAudit.builder()
                .outUserId(outUserId)
                .applyreason(staffAuditDTO.getApplyreason())
                .schoolId(currentSchoolId) // 对应数据库中的 schoolId 字段
                .status("1")               // 设置审核状态为 1（未审核）
                .delflag("0")              // 设置删除标志为 0（否）
                .build();

        // 3. 执行插入操作，将信息存进 t_staffaudit 表
        int result = this.staffAuditDao.insert(staffAudit);

        return result > 0 ? Result.success("申请提交成功，请等待审核") : Result.error("申请提交失败");
    }

    /**
     * 获取所有服务人员审核信息
     *
     * @param pageNum  页码
     * @param pageSize 页大小
     * @return
     */
    @Override
    public Result<Map<String, Object>> getAllStaffAudit(Integer pageNum, Integer pageSize) {
        // 1. 分页参数兜底
        int size = (pageSize == null || pageSize <= 0) ? 10 : pageSize;
        int current = (pageNum == null || pageNum <= 1) ? 1 : pageNum;

        // 计算偏移量：(当前页 - 1) * 每页条数
        int offset = (current - 1) * size;

        // 2. 查询基础数据
        Long total = this.staffAuditDao.selectCount();
        List<StaffAudit> staffAudits = this.staffAuditDao.selectAll(offset, size);

        // 3. 为每个员工单独处理学校名称（核心修复：把列表定义在循环内）
        for (StaffAudit staffAudit : staffAudits) {

            // 每个员工新建独立的学校名称列表，避免数据叠加
            List<String> schoolNames = new ArrayList<>();

            // 空值防护：outUserId为null时直接设空列表
            Integer outUserId = staffAudit.getOutUserId();
            if (outUserId == null) {
                staffAudit.setSchoolName(schoolNames);
                continue;
            }
            String outUserName = staffAuditDao.selectOutUserName(outUserId);

            // 查询当前用户的学校ID列表（防护空值）
            List<Integer> schoolIds = staffAuditDao.getIdByUserId(outUserId);
            if (schoolIds == null || schoolIds.isEmpty()) {
                staffAudit.setSchoolName(schoolNames);
                continue;
            }

            // 查询每个学校ID对应的名称（防护null）
            for (Integer schoolId : schoolIds) {
                String schoolName = this.staffAuditDao.selectSchoolName(schoolId);
                if (schoolName != null) { // 过滤null值
                    schoolNames.add(schoolName);
                }
            }

            // 为当前员工设置独立的学校名称列表
            staffAudit.setSchoolName(schoolNames);
            // 为当前员工设置用户名称
            staffAudit.setOutUserName(outUserName);
        }

        // 4. 封装返回结果
        HashMap<String, Object> map = new HashMap<>();
        map.put("total", total);
        map.put("staffAudits", staffAudits);
        return Result.success(map);
    }

    /**
     * 更新服务人员审核信息
     *
     * @param staffAudit 服务人员审核信息
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> updateStaffAudit(StaffAudit staffAudit) {
        // 1. 核心修复：先根据前端传来的 ID，从数据库查询完整的原始申请记录
        StaffAudit originalAudit = this.staffAuditDao.selectById(staffAudit.getStaffauditId());

        if (originalAudit == null) {
            return Result.error("未找到对应审核记录");
        }

        // 2. 准备更新审核表状态的 Wrapper
        LambdaUpdateWrapper<StaffAudit> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(staffAudit.getStatus()), StaffAudit::getStatus, staffAudit.getStatus())
                .set(StringUtils.hasText(staffAudit.getDelflag()), StaffAudit::getDelflag, staffAudit.getDelflag())
                .eq(StaffAudit::getStaffauditId, staffAudit.getStaffauditId());

        // 3. 逻辑判断：如果审核状态变为“通过（2）”
        if ("2".equals(staffAudit.getStatus())) {
            // 重要：使用从数据库查出来的 originalAudit 中的数据
            Integer outUserId = originalAudit.getOutUserId();
            Integer applySchoolId = originalAudit.getSchoolId();

            if (applySchoolId != null) {
                // 将申请时的校区 ID 正式写入关联表 t_outuser_serviceschool
                this.staffAuditDao.addStaffCurrentSchool(outUserId, applySchoolId);
                // 同步修改用户类型为服务人员
                this.staffAuditDao.updateUserType(outUserId);
            } else {
                return Result.error("审核失败：申请记录中缺失校区 ID");
            }
        }

        // 4. 执行更新 t_staffaudit 表的状态
        int update = this.staffAuditDao.update(staffAudit, lambdaUpdateWrapper);
        return update > 0 ? Result.success(update) : Result.error("更新失败");
    }




    /**
     * 根据用户ID获取服务的学校名称列表
     *
     * @param outUserId 用户ID
     * @return 学校名称列表
     */
    @Override
    public List<StaffSchoolVO> getSchoolsVOByUserId(Integer outUserId) {
        if (outUserId == null) {
            return new ArrayList<>();
        }
        return staffAuditDao.selectSchoolsByUserId(outUserId);
    }

    /**
     * 实现单纯新增逻辑：直接复用原有的 addStaffSchool
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> addServiceSchoolOnly(Integer outUserId, List<Integer> ids) {
        // 1. 参数非空校验
        if (outUserId == null || ids == null || ids.isEmpty()) {
            return Result.error("参数不能为空");
        }

        // 2. 直接调用 DAO 层已有的批量新增方法
        Integer result = this.staffAuditDao.addStaffSchool(outUserId, ids);

        return result > 0 ? Result.success("校区新增成功") : Result.error("新增失败");
    }

    /**
     * 实现单纯删除逻辑：调用新写的 deleteServiceSchool
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteServiceSchoolOnly(Integer outUserId, Integer schoolId) {
        // 1. 参数校验
        if (outUserId == null || schoolId == null) {
            return Result.error("用户ID或校区ID不能为空");
        }

        // 2. 调用 DAO 层新增的删除方法
        Integer result = this.staffAuditDao.deleteServiceSchool(outUserId, schoolId);

        return result > 0 ? Result.success("校区删除成功") : Result.error("删除失败");
    }

    /**
     * 获取审核状态
     * @param outUserId
     * @param schoolId
     * @return
     */
    @Override
    public Result<?> getAuditStatus(Integer outUserId, Integer schoolId) {
        String auditStatus = this.staffAuditDao.getAuditStatus(outUserId, schoolId);
        return auditStatus != null ? Result.success(auditStatus) : Result.error("未查询到审核状态");
    }
}
