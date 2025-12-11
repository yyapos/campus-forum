package com.shenkong.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
    private String goodsTypeName;
    /** 每年成交金额 */
    private BigDecimal annualDealAmount = BigDecimal.ZERO;
    /** 每年销售订单数*/
    private Integer annualOrderCount = 0;
    /** 每年打款金额*/
    private BigDecimal annualMerchantAmount = BigDecimal.ZERO;
    private BigDecimal totalFlow;
    /** 操作时间 */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}