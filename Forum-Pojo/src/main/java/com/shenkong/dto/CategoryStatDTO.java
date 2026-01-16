package com.shenkong.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CategoryStatDTO {
    private Integer goodsTypeId;
    /** 品类名称（如：生鲜、日用品） */
    private String goodsTypeName;
    /** 统计日期（指定日期的起始时间，格式：yyyy-MM-ddTHH:mm:ss） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime statTime;
    /** 指定日期总成交金额 */
    private BigDecimal totalDealAmount;
    /** 指定日期总销售订单数 */
    private Integer totalOrderCount;
    /** 指定日期总打款金额（merchantProfit 总和） */
    private BigDecimal totalMerchantAmount;
    /** 指定日期所属月份的总流水*/
    private BigDecimal totalMonthlyFlow;
    /** 操作时间（接口查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}