package com.shenkong.service;

import com.shenkong.dto.StaffAuditDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import com.shenkong.util.Result;

import java.util.List;
import java.util.Map;

public interface StaffAuditService {

    Result<?> addStaffAudit(StaffAuditDTO StaffAuditDTO);

    Result<Map<String, Object>> getAllStaffAudit(Integer PageNum, Integer pageSize);

    Result<Integer> updateStaffAudit(StaffAudit staffAudit);


    /**
     * 获取指定服务人员关联的所有校区名称列表
     */
    List<String> getSchoolNamesByUserId(Integer outUserId);
}
