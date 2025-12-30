package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.TRiderRule;
import com.shenkong.util.Result;

public interface RiderRuleService {
    //查询配送费规则（分页）
    Result<IPage<TRiderRule>> getRiderRuleByPage(Integer pageNum, Integer pageSize);

    //统一保存规则（自动判断新增/修改）
    Result<?> saveRiderRule(TRiderRule riderRule);

    //查询唯一的规则（供前端回显）
    Result<TRiderRule> getOnlyRiderRule();
}
