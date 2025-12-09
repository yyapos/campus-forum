package com.shenkong.service;


import java.math.BigDecimal;

public interface PlatformFlowService {

    // 查询指定日期的平台总打款金额
    BigDecimal getTotalPaymentAmountDaily(String date);

    // 当日提现金额
    BigDecimal getWithdrawalAmountDaily(String date);

    // 当日平台总流水
    BigDecimal getTotalFlowAmountDaily(String date);
}
