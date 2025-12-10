package com.shenkong.service;

import com.shenkong.util.Result;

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
     * 年统计分页查询
     * @param queryParam year+merchantId+pageNum+pageSize
     * @return {code: 200, msg: "成功", data: {total:总条数, pages:总页数, list:数据列表, pageNum:当前页, pageSize:每页条数}}
     */
    Result<Map<String, Object>> getYearTotalList(Map<String, Object> queryParam);
}