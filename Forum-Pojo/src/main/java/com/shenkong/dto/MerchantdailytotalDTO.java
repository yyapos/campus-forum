package com.shenkong.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class MerchantdailytotalDTO {

    /**
     * 日期（年月日）
     */
    private LocalDate statDate;

    /**
     * 商家Id
     */
    private Integer merchantId;

    /**
     * 当日成交金额
     */
    private BigDecimal dealAmount;

    /**
     * 当日成交订单数
     */
    private Integer orderCount;

    /**
     * 当日打款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 当日流水
     */
    private BigDecimal flowAmount;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;

    /**
     * 商家名称
     */
    private String merchantName;
}