package com.shenkong.controller;

import com.shenkong.dto.StaffAuditDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import com.shenkong.service.StaffAuditService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/staffAudit")
public class StaffAuditController {

    @Autowired
    private StaffAuditService staffAuditService;

    /**
     * 添加服务人员审核信息
     * @param staffAuditDTO 服务人员审核信息
     * @return 添加结果
     */
    @RequestMapping("/addStaffAudit")
    public Result<?> addStaffAudit(@RequestBody StaffAuditDTO staffAuditDTO) {
        return staffAuditService.addStaffAudit(staffAuditDTO);
    }

    @RequestMapping("/selectMerchantByArea")
    public Result<List<Merchant>> selectMerchantByArea(@RequestBody String area) {
        return staffAuditService.selectMerchantByArea(area);
    }

    @RequestMapping("/getAllStaffAudit")
    public Result<Map<String, Object>> getAllStaffAudit(@RequestParam(required = false) Integer pageNum,
                                                        @RequestParam(required = false) Integer pageSize) {
        return staffAuditService.getAllStaffAudit(pageNum, pageSize);
    }


}
