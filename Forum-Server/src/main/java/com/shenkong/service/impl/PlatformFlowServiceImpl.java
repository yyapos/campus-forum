package com.shenkong.service.impl;

import com.shenkong.dao.PlatformFlowDao;
import com.shenkong.service.PlatformFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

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
     * 获取指定日期平台总流水
     * @param date 日期字符串 (YYYY-MM-DD)
     * @return 当日总流水
     */
    @Override
    public BigDecimal getTotalFlowAmountDaily(String date) {
        return platformFlowDao.getDealAmountDaily(date);
    }




}
