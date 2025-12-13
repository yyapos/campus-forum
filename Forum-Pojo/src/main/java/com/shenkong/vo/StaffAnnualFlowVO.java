package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
/**
 * 服务人员年度汇总流水VO
 */
@Data
public class StaffAnnualFlowVO {
    /** 统计年份（yyyy） */
    private String statYear;
    /** 统计月份（MM） */
    private String statMonth;
    /** 服务人员名称 */
    private String serviceStaffName;
    /** 当月成交金额（元） */
    private BigDecimal dealAmount;
    /** 当月成交订单数（单） */
    private Integer orderCount;
    /** 当月提现金额（元） */
    private BigDecimal withdrawalAmount;
    /** 当月总流水（元）=成交金额 */
    private BigDecimal totalFlow;
    /** 操作时间（查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}
