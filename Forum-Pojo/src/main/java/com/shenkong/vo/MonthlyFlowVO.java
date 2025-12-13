package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class MonthlyFlowVO {
    // 月份标识，格式为 YYYY-MM
    private String month;
    // 当月总流水金额 (成交金额 + 打款金额 + 提现金额)
    private BigDecimal amount;
}
