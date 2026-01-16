package com.shenkong.dao;

import com.shenkong.vo.MonthlyFlowVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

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

    /**
     * 查询指定日期的平台当日服务收益
     * (t_order表中 orderStatus != '1' 的 platformProfit 总和)
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日服务收益总金额
     */
    BigDecimal getServiceIncomeDaily(@Param("date") String date);

    /**
     * 查询指定日期的平台订单数 (t_order)
     * (t_order表中 orderStatus != '1' 的记录数)
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日平台订单数
     */
    Integer getPlatformOrderCountDaily(@Param("date") String date);

    /**
     * 查询指定日期的骑手订单数 (t_rider_order)
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日骑手订单数
     */
    Integer getRiderOrderCountDaily(@Param("date") String date);

    /**
     * 查询指定年份平台每个月的总流水
     * @param year 年份字符串 (YYYY)
     * @return 包含每月总流水的列表
     */
    List<MonthlyFlowVO> getMonthlyTotalFlow(@Param("year") String year);
}
