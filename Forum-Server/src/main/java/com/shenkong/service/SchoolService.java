package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.util.Result;
import entity.School;

import java.util.Map;

public interface SchoolService {
    Result<IPage<Map<String,Object>>> getAllSchool(Integer pageNum, Integer pageSize);
}
