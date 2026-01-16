package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PartnerSimpleDTO;
import com.shenkong.dto.SchoolDTO;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.service.SchoolService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/school")
public class SchoolController {
    @Autowired
    private SchoolService schoolService;
    //查询校区列表
    @RequestMapping("/getAllSchool")
    public Result<IPage<SchoolDTO>> getSchoolList(@RequestBody Map<String, Object> paramMap){
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return schoolService.getAllSchool(pageNum, pageSize);
    }
    //根据合伙人姓名（校区名称）查询校区列表
    @RequestMapping("/getSchoolByCondition")
    public Result<IPage<SchoolDTO>> getSchoolByCondition(@RequestBody Map<String, Object> paramMap){
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        String partnerName = (String) paramMap.get("partnerName");
        String schoolName = (String) paramMap.get("schoolName");
        return schoolService.getAllSchoolByCondition(pageNum, pageSize, partnerName, schoolName);
    }
    //查询合伙人
    @RequestMapping("/getAllPartners")
    public Result<List<PartnerSimpleDTO>> getAllPartners() {
        return schoolService.getAllPartners();
    }
    //新增校区
    @RequestMapping("/addSchool")
    public Result<?> addSchool(@RequestBody School school){
        return schoolService.addSchool(school);
    }
    // 修改校区接口
    @RequestMapping("/updateSchool")
    public Result<?> updateSchool(@RequestBody School school) {
        return schoolService.updateSchool(school);
    }
    // 删除校区接口
    @PostMapping("/deleteSchool")
    public Result<?> deleteSchool(@RequestBody School school) {
        return schoolService.deleteSchool(school.getSchoolId());
    }
}
