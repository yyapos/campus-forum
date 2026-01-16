package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlatformFlowVO {
    // 当日总打款金额
    private BigDecimal totalPaymentAmountDaily;
    // 当日提现金额
    private BigDecimal withdrawalAmountDaily;
    // 当日平台总流水
    private BigDecimal totalFlowAmountDaily;
    // 当日成交金额
    private BigDecimal dealAmountDaily;
    // 当日服务收益
    private BigDecimal serviceIncomeDaily;
    // 当日成交订单数
    private Integer orderCountDaily;

}
