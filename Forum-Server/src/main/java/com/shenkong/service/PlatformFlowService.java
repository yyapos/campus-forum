package com.shenkong.service;


import com.shenkong.vo.MonthlyFlowVO;

import java.math.BigDecimal;
import java.util.List;

public interface PlatformFlowService {

    // 查询指定日期的平台总打款金额
    BigDecimal getTotalPaymentAmountDaily(String date);

    // 当日提现金额
    BigDecimal getWithdrawalAmountDaily(String date);

    // 当日成交金额
    BigDecimal getDealAmountDaily(String date);

    // 当日平台总流水
    BigDecimal getTotalFlowAmountDaily(String date);

    // 当日服务收益
    BigDecimal getServiceIncomeDaily(String date);

    // 当日成交订单数
    Integer getOrderCountDaily(String date);

    // 查询指定年份的月度总流水
    List<MonthlyFlowVO> getMonthlyTotalFlow(String year);
}
