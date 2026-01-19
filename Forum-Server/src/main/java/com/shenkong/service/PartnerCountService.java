package com.shenkong.service;

import com.shenkong.util.Result;

public interface PartnerCountService {

    //查询合伙人关联学校的订单统计
    Result<?> getSchoolOrderCountByPartnerId(
            Integer partnerId,
            Integer pageNum,
            Integer pageSize);
    //根据校区ID统计合伙人收益和订单数据
    Result<?> getSchoolPartnerStats(Integer schoolId);
    //根据校区ID查询过去7天每日收益（含今天）
    Result<?> getSchoolSevenDayProfit(Integer schoolId);
    //根据合伙人ID查询关联的有效校区列表
    Result<?> getSchoolListByPartnerId(Integer partnerId);
}