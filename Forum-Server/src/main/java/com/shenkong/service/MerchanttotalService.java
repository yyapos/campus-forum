package com.shenkong.service;

import com.shenkong.dto.MerchantMonthiltotalDTO;
import com.shenkong.dto.MerchantYeartotalDTO;
import com.shenkong.util.Result;

import java.util.List;
import java.util.Map;

public interface MerchanttotalService {

    /**
     * 月统计分页查询
     * @param queryParam month+merchantName+pageNum+pageSize
     * @return {code: 200, msg: "成功", data: {total:总条数, pages:总页数, list:数据列表, pageNum:当前页, pageSize:每页条数}}
     */
    Result<Map<String, Object>> getMonthTotalList(Map<String, Object> queryParam);

    /**
     * 日详情分页查询
     * @param queryParam month+merchantId+statDate+pageNum+pageSize
     * @return {code: 200, msg: "成功", data: {total:总条数, pages:总页数, list:数据列表, pageNum:当前页, pageSize:每页条数}}
     */
    Result<Map<String, Object>> getDayDetailList(Map<String, Object> queryParam);

    /**
     * 年统计查询（不分页）：查询指定商家历年的数据汇总
     * @param queryParam merchantId
     * @return 历年统计列表
     */
    Result<List<Map<String, Object>>> getYearTotalList(Map<String, Object> queryParam);

    /**
     * 商家月度趋势统计（用于统计图，1-12月完整数据）
     * @param queryParam year + merchantId
     */
    Result<List<Map<String, Object>>> getMerchantMonthlyTrend(Map<String, Object> queryParam);

    /**
     * 商家端 - 获取看板核心统计数据（蓝色区域）
     * @param merchantId 商家ID
     */
    Result<Map<String, Object>> getMerchantHeaderStats(Integer merchantId);

    /**
     * 商家端 - 获取近N天趋势数据（7天/30天）包括订单和流水
     * @param merchantId 商家ID
     * @param days 天数
     */
    Result<List<Map<String, Object>>> getRecentDaysTrend(Integer merchantId, Integer days);

    /**
     * 商家端 - 获取商家历史总概览（总流水 + 总订单数）
     */
    Result<Map<String, Object>> getMerchantTotalOverview(Integer merchantId);
    /**
     * 商家端 - 获取近5年年度统计数据（流水与订单数）
     * @param merchantId 商家ID
     */
    Result<List<Map<String, Object>>> getFiveYearStats(Integer merchantId);

    /**
     * 商家端 - 获取近N天商家纯收益趋势统计 (新增)
     * @param merchantId 商家ID
     * @param days 天数 (如 7 或 30)
     */
    Result<List<Map<String, Object>>> getRecentMerchantProfitTrend(Integer merchantId, Integer days);
}