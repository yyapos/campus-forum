package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.TRiderRule;
import com.shenkong.util.Result;

public interface RiderRuleService {
    //查询配送费设置
    Result<IPage<TRiderRule>> getRiderRuleByPage(Integer pageNum, Integer pageSize);
    // 新增配送费规则（独立）
    Result<?> addRiderRule(TRiderRule riderRule);
    // 修改配送费规则（独立）
    Result<?> updateRiderRule(TRiderRule riderRule);
}
