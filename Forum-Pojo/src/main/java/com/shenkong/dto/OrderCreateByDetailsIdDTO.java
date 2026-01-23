package com.shenkong.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderCreateByDetailsIdDTO {
    private Integer sendOrderDetailsId; // 订单详情ID
    private BigDecimal paymentAmount;   // 付款金额
    private Integer outUserId;          // 用户ID
}