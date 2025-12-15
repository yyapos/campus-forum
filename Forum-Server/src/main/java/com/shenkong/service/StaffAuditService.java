package com.shenkong.service;

import com.shenkong.dto.StaffAuditDTO;
import com.shenkong.dto.StaffUpdateDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import com.shenkong.util.Result;

import java.util.List;
import java.util.Map;

public interface StaffAuditService {

    Result<?> addStaffAudit(StaffAuditDTO StaffAuditDTO);

    Result<List<Merchant>> selectMerchantByArea(String area);

    Result<Map<String, Object>> getAllStaffAudit(Integer PageNum, Integer pageSize);

    Result<Integer> updateStaffAudit(StaffUpdateDTO staffUpdateDTO);
}
