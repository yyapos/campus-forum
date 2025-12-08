package com.shenkong.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TRiderRule {
    private Integer ruleId;
    // 规则类型：distance（按距离）、time（按时间）
    private String ruleType;
    // 每公里价格
    private BigDecimal perKmFee;
    // 白天配送费（ruleType=time时必填）
    private BigDecimal dayFee;
    // 夜间配送费（ruleType=time时必填）
    private BigDecimal nightFee;
    // 白天时段开始（如"08:00"，ruleType=time时必填）
    private String dayStart;
    // 白天时段结束（如"18:00"，ruleType=time时必填）
    private String dayEnd;
    // 是否生效："1"生效、"0"不生效
    private String isDefault;
}