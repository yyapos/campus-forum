package com.shenkong.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 合伙人端：首页单个商家今日数据统计VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantDataVO {
    // 今日营业额 (元)
    private BigDecimal todayTurnover;
    // 今日订单数 (笔)
    private Integer todayOrderCount;
    // 已完成订单 (笔)
    private Integer completedOrderCount;
}