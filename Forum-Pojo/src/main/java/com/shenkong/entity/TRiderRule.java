package com.shenkong.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TRiderRule {
    private Integer ruleId;
    // 每公里价格
    private BigDecimal perKmFee;
    // 白天配送费（ruleType=time时必填）
    private BigDecimal dayFee;
    // 夜间配送费（ruleType=time时必填）
    private BigDecimal nightFee;
}