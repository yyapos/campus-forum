package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.dto.SchoolSimpleDTO;
import com.shenkong.entity.School;
import com.shenkong.util.Result;
import com.shenkong.vo.PartnerListVO;

import java.util.List;
import java.util.Map;

public interface PartnerService {
    //查询合伙人
    Result<IPage<PartnerListVO>> getAllPartners(Integer pageNum, Integer pageSize);
    //根据合伙人姓名或者合伙人管理区域查询合伙人列表
    Result<IPage<PartnerDTO>> getPartnerByCondition(
            Integer pageNum,
            Integer pageSize,
            String partnerName,
            String schoolName
    );
    //查询审核通过的合伙人（带校区名称）
    Result<IPage<PartnerDTO>> getPassedPartners(Integer pageNum, Integer pageSize);
    //查询所有未删除的校区
    Result<List<SchoolSimpleDTO>> getAllSchools();
    //新增合伙人（含二维码生成）
    Result<?> addPartner(PartnerDTO partnerDTO);
    //修改合伙人信息
    Result<?> updatePartner(PartnerDTO partnerDTO);
    //删除合伙人
    Result<?> deletePartner(Integer partnerId);
    //修改合伙人审核状态
    Result<?> updatePartnerStatus(PartnerDTO partnerDTO);
    // 根据ID查询合伙人详情
    Result<PartnerDTO> getPartnerById(Integer partnerId);
    //删除审核记录
    Result<?> deleteAuditRecord(Integer partnerId);
}
