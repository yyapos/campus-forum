package com.shenkong.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 品类月度流水DTO
 */
@Data
public class MonthlyFlowDTO {
    /** 统计月份（YYYY-MM） */
    private String statMonth;
    /** 品类名称 */
    private String goodsTypeName;
    /** 每月成交金额（无数据则0） */
    private BigDecimal monthlyDealAmount = BigDecimal.ZERO;
    /** 每月销售订单数（无数据则0） */
    private Integer monthlyOrderCount = 0;
    /** 每月打款金额（无数据则0） */
    private BigDecimal monthlyMerchantAmount = BigDecimal.ZERO;
    private BigDecimal totalFlow;
    /** 操作时间（查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}