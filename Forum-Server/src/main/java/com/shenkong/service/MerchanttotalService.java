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
}