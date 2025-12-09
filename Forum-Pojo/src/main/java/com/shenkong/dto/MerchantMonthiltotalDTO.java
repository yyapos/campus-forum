package com.shenkong.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class MerchantMonthiltotalDTO {

    // 商户Id
    private Integer merchantId;
    // 日期（年月）
    private String month;
    // 成交金额
    private BigDecimal dealAmount;
    // 成交订单数
    private Integer orderCount;
    // 月打款金额
    private BigDecimal paymentAmount;
    // 月流水
    private BigDecimal flowAmount;
    // 操作时间
    private LocalDateTime operationTime;
    // 商户名称
    private String merchantName;

}
