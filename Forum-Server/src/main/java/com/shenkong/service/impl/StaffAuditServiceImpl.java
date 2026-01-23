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
        List<Integer> schoolLists = this.staffAuditDao.selectSchoolLists(outUserId);

        Integer i = this.staffAuditDao.selectOutUser(outUserId);

        if (i == 2 && schoolLists.contains(staffAuditDTO.getCurrentSchoolId())) {
            return Result.error("该用户已经是当前校区的服务人员");
        } else if (i == 2 && !schoolLists.contains(staffAuditDTO.getCurrentSchoolId())) {
            StaffAudit staffAudit = new StaffAudit();
            BeanUtils.copyProperties(staffAuditDTO, staffAudit);

            List<Integer> ids = staffAuditDTO.getIds();
            ids.add(staffAuditDTO.getCurrentSchoolId());

            Integer i1 = this.staffAuditDao.addStaffSchool(outUserId, ids);
            int insert = this.staffAuditDao.insert(staffAudit);
            return insert > 0 ? Result.success(insert) : Result.error("添加失败");
        if(i == null){
            return Result.error("该用户不存在");
        }
        if (i==2){
            return Result.error("该用户已经是服务人员");
        }


            StaffAudit staffAudit = new StaffAudit();
            BeanUtils.copyProperties(staffAuditDTO, staffAudit);

            List<Integer> ids = staffAuditDTO.getIds();
           ids.add(staffAuditDTO.getCurrentSchoolId());

            Integer i1 = this.staffAuditDao.addStaffSchool(outUserId, ids);
            int insert = this.staffAuditDao.insert(staffAudit);
            return insert > 0 ? Result.success(insert) : Result.error("添加失败");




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
        pageNum = pageNum == null ? 0 : pageNum;
        pageSize = pageSize == null ? 10 : pageSize;

        // 2. 查询基础数据
        Long total = this.staffAuditDao.selectCount();
        List<StaffAudit> staffAudits = this.staffAuditDao.selectAll(pageNum, pageSize);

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
    public Result<Integer> updateStaffAudit(StaffAudit staffAudit){
        LambdaUpdateWrapper<StaffAudit> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(staffAudit.getStatus()),StaffAudit::getStatus,staffAudit.getStatus())
                .set(StringUtils.hasText(staffAudit.getDelflag()),StaffAudit::getDelflag,staffAudit.getDelflag())
                .eq(StaffAudit::getStaffauditId,staffAudit.getStaffauditId());
        if (staffAudit.getStatus().equals("2")){
            Integer outUserId = staffAudit.getOutUserId();
            this.staffAuditDao.updateUserType(outUserId);
        }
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
}
