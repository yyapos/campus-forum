package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.shenkong.dto.PartnerSimpleDTO;
import com.shenkong.dto.SchoolDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.util.Result;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface SchoolDao extends BaseMapper<School> {
    //查询校区列表
    IPage<SchoolDTO> selectAllSchool(IPage<SchoolDTO> page);
    //根据合伙人姓名（校区名称）查询校区列表
    IPage<SchoolDTO> selectAllSchoolByCondition(
            IPage<SchoolDTO> page,
            @Param("partnerName") String partnerName,
            @Param("schoolName") String schoolName
    );
    //查询合伙人
    List<PartnerSimpleDTO> selectAllPartners();
    // 校验 t_partner 中是否存在该 partnerId（且未删除）
    Integer checkPartnerIdExists(@Param("partnerId") Integer partnerId);
    // 校验 schoolId 是否存在（且未删除）
    Integer checkSchoolIdExists(@Param("schoolId") Integer schoolId);
    // 批量插入校区-合伙人关联
    int insertPartnerSchoolBatch(@Param("list") List<Map<String, Integer>> partnerSchoolMapList);
    // 根据校区ID删除所有关联
    int deletePartnerSchoolBySchoolId(@Param("schoolId") Integer schoolId);
    // 新增：校验校区名称是否已存在（未删除）
    Integer checkSchoolNameExists(@Param("schoolName") String schoolName);
}
