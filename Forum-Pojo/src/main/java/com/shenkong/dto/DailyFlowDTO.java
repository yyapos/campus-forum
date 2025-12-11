package com.shenkong.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 品类年度每日流水DTO
 */
@Data
public class DailyFlowDTO {
    /** 日期（yyyy-MM-dd） */
    private LocalDate date;
    /** 品类名称 */
    private String goodsTypeName;
    /** 当日成交金额（无数据则0） */
    private BigDecimal dailyDealAmount = BigDecimal.ZERO;
    /** 当日销售订单数（无数据则0） */
    private Integer dailyOrderCount = 0;
    /** 当日打款金额（无数据则0） */
    private BigDecimal dailyMerchantAmount = BigDecimal.ZERO;
    private BigDecimal totalFlow;
    /** 操作时间（查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}