package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.AnnualMultiYearFlowDTO;
import com.shenkong.dto.CategoryStatDTO;
import com.shenkong.dto.DailyFlowDTO;
import com.shenkong.dto.MonthlyFlowDTO;
import com.shenkong.util.Result;

import java.util.Map;

public interface CategoryStatService {
    //查询某天的流水
    Result<IPage<CategoryStatDTO>> getDailyCategoryStat(Map<String, Object> paramMap);
    //时间+品类组合查询
    Result<IPage<CategoryStatDTO>> queryCategoryStatByCondition(Map<String, Object> paramMap);
    //查询品类某年每日流水（带分页）
    Result<IPage<DailyFlowDTO>> queryMonthDailyFlow(Map<String, Object> paramMap);
    //查询品类某年12个月流水（带分页）
    Result<IPage<MonthlyFlowDTO>> queryYearMonthlyFlow(Map<String, Object> paramMap);
    //查询品类某几年流水（带分页）
    Result<IPage<AnnualMultiYearFlowDTO>> queryMultiYearFlow(Map<String, Object> paramMap);
    //查询品类某天流水（单条汇总）
    Result<DailyFlowDTO> queryCategoryDaySingleFlow(Map<String, Object> paramMap);
}
