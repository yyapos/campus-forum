package com.shenkong.controller;

import com.shenkong.dto.StaffAuditDTO;
import com.shenkong.dto.StaffSchoolDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import com.shenkong.service.StaffAuditService;
import com.shenkong.util.Result;
import com.shenkong.vo.StaffSchoolVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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

    /**
     * 获取所有服务人员审核信息
     * @param pageNum  页码
     * @param pageSize 页大小
     * @return 服务人员审核信息列表
     */
    @RequestMapping("/getAllStaffAudit")
    public Result<Map<String, Object>> getAllStaffAudit(@RequestParam(required = false) Integer pageNum,
                                                        @RequestParam(required = false) Integer pageSize) {
        return staffAuditService.getAllStaffAudit(pageNum, pageSize);
    }
    /**
     * 更新服务人员审核信息
     * @param staffAudit 服务人员审核信息
     * @return 更新结果
     */
    @RequestMapping("/updateStaffAudit")
    public Result<Integer> updateStaffAudit(@RequestBody StaffAudit staffAudit) {
        return staffAuditService.updateStaffAudit(staffAudit);
    }


    /**
     * 接口：获取服务人员关联的校区详情
     * @param  outUserId 用户ID
     *
     */
    @RequestMapping("/getSchools")
    public Result<List<StaffSchoolVO>> getSchoolsVO(@RequestParam Integer outUserId) {
        List<StaffSchoolVO> voList = staffAuditService.getSchoolsVOByUserId(outUserId);
        return Result.success(voList);
    }

    /**
     * 接口：单纯给服务人员增加服务校区（POST JSON）
     * @param staffSchoolDTO 包含用户ID和校区ID列表的对象
     */
    @PostMapping("/addServiceSchool")
    public Result<?> addServiceSchoolOnly(@RequestBody StaffSchoolDTO staffSchoolDTO) {
        return staffAuditService.addServiceSchoolOnly(
                staffSchoolDTO.getOutUserId(),
                staffSchoolDTO.getIds()
        );
    }

    /**
     * 接口：单纯删除服务人员的某个服务校区
     * @param outUserId 用户ID
     * @param schoolId 校区ID
     */
    @RequestMapping("/deleteServiceSchool")
    public Result<?> deleteServiceSchoolOnly(@RequestParam Integer outUserId, @RequestParam Integer schoolId) {
        return staffAuditService.deleteServiceSchoolOnly(outUserId, schoolId);
    }

    /**
     * 获取用户当前校区审核状态
     * @param outUserId 用户ID
     * @param schoolId 当前校区ID
     * @return 审核状态
     */
    @RequestMapping("/getAuditStatus")
    public Result<?> getAuditStatus(@RequestParam Integer outUserId, @RequestParam Integer schoolId) {
        return staffAuditService.getAuditStatus(outUserId, schoolId);
    }

}
