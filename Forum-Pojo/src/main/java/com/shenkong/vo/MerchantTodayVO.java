package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 商家端今日经营概况展示
 */
@Data
public class MerchantTodayVO {
    private Integer todayOrderCount; // 今日订单数量
    private BigDecimal todayIncome;   // 今日预计收益
}
