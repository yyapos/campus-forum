package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PartnerSimpleDTO;
import com.shenkong.dto.SchoolDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.util.Result;

import java.util.List;

public interface SchoolService {
    //查询校区列表
    Result<IPage<SchoolDTO>> getAllSchool(Integer pageNum, Integer pageSize);
    //根据合伙人姓名（校区名称）查询校区列表
    Result<IPage<SchoolDTO>> getAllSchoolByCondition(Integer pageNum, Integer pageSize, String partnerName,String schoolName);
    //查询合伙人
    Result<List<PartnerSimpleDTO>> getAllPartners();
    //新增校区
    Result<?> addSchool(School school);
    //修改校区
    Result<?> updateSchool(School school);
    // 删除校区
    Result<?> deleteSchool(Integer schoolId);
}
