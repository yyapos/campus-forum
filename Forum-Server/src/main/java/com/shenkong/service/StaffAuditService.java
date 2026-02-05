package com.shenkong.service;

import com.shenkong.dto.StaffAuditDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import com.shenkong.util.Result;
import com.shenkong.vo.StaffSchoolVO;

import java.util.List;
import java.util.Map;

public interface StaffAuditService {

    Result<?> addStaffAudit(StaffAuditDTO StaffAuditDTO);

    Result<Map<String, Object>> getAllStaffAudit(Integer PageNum, Integer pageSize);

    Result<Integer> updateStaffAudit(StaffAudit staffAudit);


    /**
     * 获取指定服务人员关联的所有校区信息列表（VO包装）
     */
    List<StaffSchoolVO> getSchoolsVOByUserId(Integer outUserId);
    /**
     * 单纯新增服务人员的校区绑定
     * @param outUserId 用户ID
     * @param ids 校区ID列表
     */
    Result<?> addServiceSchoolOnly(Integer outUserId, List<Integer> ids);

    /**
     * 单纯删除服务人员的某个校区绑定
     * @param outUserId 用户ID
     * @param schoolId 校区ID
     */
    Result<?> deleteServiceSchoolOnly(Integer outUserId, Integer schoolId);

    /**
     * 获取指定服务人员当前校区的审核状态
     * @param outUserId 用户ID
     * @param schoolId 当前校区ID
     */
    Result<?> getAuditStatus(Integer outUserId, Integer schoolId);
}
