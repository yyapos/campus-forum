package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.TRiderRule;
import com.shenkong.service.RiderRuleService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/riderRule")
public class RiderRuleController {
    @Autowired
    private RiderRuleService riderRuleService;
    @RequestMapping("/getRule")
    public Result<TRiderRule> getRiderRule() {
        return riderRuleService.getOnlyRiderRule();
    }
    //新增配送费规则
    @RequestMapping("/saveRule")
    public Result<?> saveRiderRule(@RequestBody TRiderRule riderRule) {
        return riderRuleService.saveRiderRule(riderRule);
    }
}
