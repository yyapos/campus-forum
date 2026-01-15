package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.shenkong.dto.PartnerDTO;
import com.shenkong.dto.SchoolDTO;
import com.shenkong.dto.SchoolSimpleDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.vo.PartnerListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface PartnerDao extends BaseMapper<Partner> {
    //查询合伙人列表
    IPage<PartnerListVO> selectAllPartners(IPage<PartnerListVO> page);
    //分页查询合伙人列表（支持按partnerName/address条件查询）
    IPage<PartnerDTO> selectPartnerByCondition(
            IPage<PartnerDTO> page,
            @Param("partnerName") String partnerName,
            @Param("schoolName") String schoolName
    );
    // 查询审核通过的合伙人
    IPage<PartnerDTO> selectPassedPartners(IPage<PartnerDTO> page);

    // 查询所有未删除的校区
    List<SchoolSimpleDTO> selectAllSchools();
    // 批量插入合伙人-校区关联
    int insertPartnerSchoolBatch(@Param("list") List<Map<String, Integer>> partnerSchoolMapList);

    //根据合伙人ID删除所有关联校区
    int deletePartnerSchoolByPartnerId(@Param("partnerId") Integer partnerId);

    //校验校区ID是否存在
    Integer checkSchoolIdExists(@Param("schoolId") Integer schoolId);
    //校验合伙人是否存在
    Integer checkPartnerIdExists(@Param("partnerId") Integer partnerId);
    // 更新合伙人二维码路径（插入后调用）
    int updateReferralCode(@Param("partnerId") Integer partnerId, @Param("referralCode") String referralCode);
    //查询「审核组」字典表的有效key（校验status是否合法）
    List<String> selectValidAuditStatusKeys();
    // 根据ID查询合伙人详情
    PartnerDTO selectPartnerDetailById(@Param("partnerId") Integer partnerId);
}
