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
    public Result<IPage<TRiderRule>> getRiderRuleByPage(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return riderRuleService.getRiderRuleByPage(pageNum, pageSize);
    }
    //新增配送费规则
    @RequestMapping("/addRule")
    public Result<?> addRiderRule(@RequestBody TRiderRule riderRule) {
        return riderRuleService.addRiderRule(riderRule);
    }
    // 修改配送费规则
    @RequestMapping(value = "/updateRule")
    public Result<?> updateRiderRule(@RequestBody TRiderRule riderRule) {
        return riderRuleService.updateRiderRule(riderRule);
    }
}
