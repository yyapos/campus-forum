package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.service.SchoolService;
import com.shenkong.util.Result;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/school")
public class SchoolController {
    @Autowired
    private SchoolService schoolService;
    @Data
    static class PageParam{
        private Integer pageNum = 1;
        private Integer pageSize = 10;
    }
    @RequestMapping("/getAllSchool")
    public Result<IPage<Map<String,Object>>> getAllSchool(@RequestBody PageParam pageParam){
        return schoolService.getAllSchool(pageParam.getPageNum(), pageParam.getPageSize());
    }
}
