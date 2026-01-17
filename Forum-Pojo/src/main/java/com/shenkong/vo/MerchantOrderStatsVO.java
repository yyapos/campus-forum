package com.shenkong.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 商家工作台：今日订单统计视图对象
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantOrderStatsVO implements Serializable {

    // 今日订单总数
    private Integer todayOrderCount;

    // 已支付订单数 (状态：2,3,4,5,6,7)
    private Integer paidOrderCount;

    // 待支付订单数 (状态：1)
    private Integer pendingPayCount;

    // 已完成订单数 (状态：4)
    private Integer completedOrderCount;
}