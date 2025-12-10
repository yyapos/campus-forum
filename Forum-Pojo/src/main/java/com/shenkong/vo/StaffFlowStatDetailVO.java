package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StaffFlowStatDetailVO {
    private Integer serviceStaffId;
    /** 统计月份（yyyy-MM） */
    private String statMonth;
    /** 服务人员名称 */
    private String serviceStaffName;
    /** 成交金额（元） */
    private BigDecimal dealAmount;
    /** 成交订单数（单） */
    private Integer orderCount;
    /** 提现金额（元） */
    private BigDecimal withdrawalAmount;
    /** 总流水（元） */
    private BigDecimal totalFlow;
    /** 操作时间（查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}