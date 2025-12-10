package com.shenkong.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 品类多年度流水DTO
 */
@Data
public class AnnualMultiYearFlowDTO {
    /** 统计年份（YYYY） */
    private Integer statYear;
    /** 品类名称 */
    private String categoryName;
    /** 每年成交金额（无数据则0） */
    private BigDecimal annualDealAmount = BigDecimal.ZERO;
    /** 每年销售订单数（无数据则0） */
    private Integer annualOrderCount = 0;
    /** 每年打款金额（无数据则0） */
    private BigDecimal annualMerchantAmount = BigDecimal.ZERO;
    /** 操作时间（查询时间） */
    private LocalDateTime operateTime;
}