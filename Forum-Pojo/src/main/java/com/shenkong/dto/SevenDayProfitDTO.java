package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * 7天每日收益
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SevenDayProfitDTO {
    /**
     * 简化日期（如1.1、1.19）
     */
    private String simpleDate;
    /**
     * 当日已完成订单的合伙人收益
     */
    private BigDecimal dailyProfit;
}