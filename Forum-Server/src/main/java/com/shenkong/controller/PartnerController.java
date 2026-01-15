package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.dto.SchoolSimpleDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.service.PartnerService;
import com.shenkong.util.Result;
import com.shenkong.vo.PartnerListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/partner")
public class PartnerController {
    @Autowired
    private PartnerService partnerService;
    //查询合伙人列表
    @RequestMapping("/getAllPartners")
    public Result<IPage<PartnerListVO>> getAllPartners(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return partnerService.getAllPartners(pageNum, pageSize);
    }
    // 按条件查询合伙人接口
    @RequestMapping("/getPartnerByCondition")
    public Result<IPage<PartnerDTO>> getPartnerByCondition(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        String partnerName = (String) paramMap.get("partnerName");
        String schoolName  = (String) paramMap.get("schoolName");
        return partnerService.getPartnerByCondition(pageNum, pageSize, partnerName, schoolName );
    }
    //查询审核通过的合伙人（带校区名称）
    @RequestMapping("/getPassedPartners")
    public Result<IPage<PartnerDTO>> getPassedPartners(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return partnerService.getPassedPartners(pageNum, pageSize);
    }

    //查询所有未删除的校区
    @RequestMapping("/getAllSchools")
    public Result<List<SchoolSimpleDTO>> getAllSchools() {
        return partnerService.getAllSchools();
    }
    // 新增合伙人接口
    @RequestMapping("/addPartner")
    public Result<?> addPartner(@RequestBody PartnerDTO partnerDTO) {
        return partnerService.addPartner(partnerDTO);
    }
    //修改合伙人接口
    @RequestMapping("/updatePartner")
    public Result<?> updatePartner(@RequestBody PartnerDTO partnerDTO) {
        return partnerService.updatePartner(partnerDTO);
    }
    //删除合伙人接口
    @RequestMapping("deletePartner")
    public Result<?> deletePartner(@RequestBody Partner partner) {
        return partnerService.deletePartner(partner.getPartnerId());
    }
    // 修改审核状态接口
    @RequestMapping("/updatePartnerStatus")
    public Result<?> updatePartnerStatus(@RequestBody PartnerDTO partnerDTO) {
        return partnerService.updatePartnerStatus(partnerDTO);
    }
    // 根据 partnerId 查询合伙人详情
    @RequestMapping("/getPartnerById")
    public Result<PartnerDTO> getPartnerById(@RequestBody Map<String, Object> paramMap) {
        Integer partnerId = paramMap.get("partnerId") != null ? (Integer) paramMap.get("partnerId") : null;
        if (partnerId == null) {
            return Result.error("合伙人ID不能为空");
        }
        return partnerService.getPartnerById(partnerId);
    }
    /**
     * 删除审核记录
     */
    @RequestMapping("/deleteAuditRecord")
    public Result<?> deleteAuditRecord(@RequestBody Map<String, Object> paramMap) {
        // 提取合伙人ID参数
        Integer partnerId = paramMap.get("partnerId") != null ? (Integer) paramMap.get("partnerId") : null;
        if (partnerId == null) {
            return Result.error("合伙人ID不能为空！");
        }
        return partnerService.deleteAuditRecord(partnerId);
    }
}
