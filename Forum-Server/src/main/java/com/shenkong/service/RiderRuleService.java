package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.TRiderRule;
import com.shenkong.util.Result;

public interface RiderRuleService {
    //查询配送费设置
    Result<IPage<TRiderRule>> getRiderRuleByPage(Integer pageNum, Integer pageSize);
    //设置配送费规则（支持新增/更新）
    Result<?> setRiderRule(TRiderRule riderRule);
}
