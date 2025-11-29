package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.School;
import com.shenkong.util.Result;

public interface SchoolService {
    Result<IPage<School>> getAllSchool(Integer pageNum, Integer pageSize);
}
