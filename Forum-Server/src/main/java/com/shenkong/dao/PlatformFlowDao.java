package com.shenkong.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

@Mapper
public interface PlatformFlowDao {
    /**
     * 查询指定日期的平台总打款金额
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总打款金额
     */
    BigDecimal getTotalPaymentAmountDaily(@Param("date") String date);

    /**
     * 查询指定日期的平台当日总提现金额（骑手+服务人员）
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总提现金额
     */
    BigDecimal getWithdrawalAmountDaily(@Param("date") String date);

    /**
     * 查询指定日期的平台当日成交订单总金额
     * (t_order表中 orderStatus != '1' 的 paymentAmount 总和)
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日成交总金额
     */
    BigDecimal getDealAmountDaily(@Param("date") String date);

}
