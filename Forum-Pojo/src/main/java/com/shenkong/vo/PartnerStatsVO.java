package com.shenkong.vo;

import lombok.Data;

@Data
public class PartnerStatsVO {
    // 累计总订单数
    private Integer allTotalOrders;
    // 今日总订单数
    private Integer todayTotalOrders;
}
