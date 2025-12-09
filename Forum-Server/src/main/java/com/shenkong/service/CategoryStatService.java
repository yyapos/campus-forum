package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.CategoryStatDTO;
import com.shenkong.util.Result;

import java.util.Map;

public interface CategoryStatService {
    //查询某天的流水
    Result<IPage<CategoryStatDTO>> getDailyCategoryStat(Map<String, Object> paramMap);
    //时间+品类组合查询
    Result<IPage<CategoryStatDTO>> queryCategoryStatByCondition(Map<String, Object> paramMap);
}
