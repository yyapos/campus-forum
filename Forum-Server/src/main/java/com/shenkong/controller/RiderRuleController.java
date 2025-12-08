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
    /**
     * 设置配送费规则（支持新增/更新）
     */
    @RequestMapping("/setRule")
    public Result<?> setRiderRule(@RequestBody TRiderRule riderRule) {
        return riderRuleService.setRiderRule(riderRule);
    }
}
