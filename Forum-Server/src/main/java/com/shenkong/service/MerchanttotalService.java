package com.shenkong.service;

import java.util.Map;

public interface MerchanttotalService {

    /**
     * 月统计分页查询
     * @param queryParam month+merchantId+merchantName+pageNum+pageSize
     * @return {total:总条数, pages:总页数, list:数据列表, pageNum:当前页, pageSize:每页条数}
     */
    Map<String, Object> getMonthTotalList(Map<String, Object> queryParam);

    /**
     * 日详情分页查询
     * @param queryParam month+merchantId+pageNum+pageSize
     * @return 分页结果
     */
    Map<String, Object> getDayDetailList(Map<String, Object> queryParam);

    /**
     * 年统计分页查询
     * @param queryParam year+merchantId+merchantName+pageNum+pageSize
     * @return 分页结果
     */
    Map<String, Object> getYearTotalList(Map<String, Object> queryParam);
}