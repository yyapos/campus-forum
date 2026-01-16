package com.shenkong.service.impl;

import com.shenkong.dao.PlatformFlowDao;
import com.shenkong.service.PlatformFlowService;
import com.shenkong.vo.MonthlyFlowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PlatformFlowServiceImpl implements PlatformFlowService {

    @Autowired
    private PlatformFlowDao platformFlowDao;

    /**
     * 获取指定日期平台总打款金额
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总打款金额
     */
    @Override
    public BigDecimal getTotalPaymentAmountDaily(String date) {
        return platformFlowDao.getTotalPaymentAmountDaily(date);
    }

    /**
     * 获取指定日期平台总提现金额
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总提现金额
     */
    @Override
    public BigDecimal getWithdrawalAmountDaily(String date) {
        return platformFlowDao.getWithdrawalAmountDaily(date);
    }

    /**
     * 获取指定日期平台总成交金额
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总成交金额
     */
    @Override
    public BigDecimal getDealAmountDaily(String date) {
        return platformFlowDao.getDealAmountDaily(date);
    }

    /**
     * 获取指定日期平台总流水金额
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总流水金额
     */
    @Override
    public BigDecimal getTotalFlowAmountDaily(String date) {
        // 1. 获取当日成交金额
        BigDecimal dealAmount = platformFlowDao.getDealAmountDaily(date);
        // 2. 获取当日打款金额
        BigDecimal paymentAmount = platformFlowDao.getTotalPaymentAmountDaily(date);
        // 3. 获取当日提现金额
        BigDecimal withdrawalAmount = platformFlowDao.getWithdrawalAmountDaily(date);

        // 确保所有参与运算的值都不是 null，如果 DAO 返回 null，则视为 0
        BigDecimal safeDeal = dealAmount != null ? dealAmount : BigDecimal.ZERO;
        BigDecimal safePayment = paymentAmount != null ? paymentAmount : BigDecimal.ZERO;
        BigDecimal safeWithdrawal = withdrawalAmount != null ? withdrawalAmount : BigDecimal.ZERO;

        // 4. 安全计算总流水： Deal + Payment + Withdrawal
        BigDecimal totalFlow = safeDeal
                .add(safePayment)
                .add(safeWithdrawal);

        return totalFlow;
    }

    /**
     * 获取指定日期平台总服务收益
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总服务收益
     */
    @Override
    public BigDecimal getServiceIncomeDaily(String date) {
        return platformFlowDao.getServiceIncomeDaily(date);
    }

    /**
     * 获取指定日期平台订单数
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日平台订单数
     */
    @Override
    public Integer getOrderCountDaily(String date) {
        // 获取平台订单数 (t_order)
        Integer platformCount = platformFlowDao.getPlatformOrderCountDaily(date);
        // 获取骑手订单数 (t_rider_order)
        Integer riderCount = platformFlowDao.getRiderOrderCountDaily(date);

        // 总订单数 = 平台订单数 + 骑手订单数
        return platformCount + riderCount;
    }

    /**
     * 获取指定年平台总流水
     * @param year 年份字符串 (YYYY)
     * @return 指定年平台总流水
     */
    @Override
    public List<MonthlyFlowVO> getMonthlyTotalFlow(String year) {
        return platformFlowDao.getMonthlyTotalFlow(year);
    }


}
