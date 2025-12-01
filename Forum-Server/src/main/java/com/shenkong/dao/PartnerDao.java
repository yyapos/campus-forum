package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.entity.Partner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PartnerDao extends BaseMapper<Partner> {
    //查询合伙人列表
    IPage<PartnerDTO> selectAllPartners(IPage<PartnerDTO> page);
    //分页查询合伙人列表（支持按partnerName/address条件查询）
    IPage<PartnerDTO> selectPartnerByCondition(
            IPage<PartnerDTO> page,
            @Param("partnerName") String partnerName,
            @Param("address") String address
    );
    //校验合伙人是否存在
    Integer checkPartnerIdExists(@Param("partnerId") Integer partnerId);
    // 更新合伙人二维码路径（插入后调用）
    int updateReferralCode(@Param("partnerId") Integer partnerId, @Param("referralCode") String referralCode);
    //查询「审核组」字典表的有效key（校验status是否合法）
    List<String> selectValidAuditStatusKeys();
}
