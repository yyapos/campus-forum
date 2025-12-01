package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.entity.Partner;
import com.shenkong.service.PartnerService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/partner")
public class PartnerController {
    @Autowired
    private PartnerService partnerService;
    /**
     * 分页查询合伙人列表（默认返回上级合伙人姓名）
     * @param -pageNum 页码（默认1）
     * @param -pageSize 每页条数（默认10）
     * @return 统一Result结果
     */
    @RequestMapping("/getAllPartners")
    public Result<IPage<PartnerDTO>> getAllPartners(@RequestBody Map<String, Object> paramMap) {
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
        String address = (String) paramMap.get("address");
        return partnerService.getPartnerByCondition(pageNum, pageSize, partnerName, address);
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
}
