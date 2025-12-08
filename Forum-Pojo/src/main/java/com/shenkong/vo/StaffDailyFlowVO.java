package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StaffDailyFlowVO {
    /** 统计日期（yyyy-MM-dd） */
    private String statDate;
    /** 服务人员名称 */
    private String serviceStaffName;
    /** 当日成交金额（元） */
    private BigDecimal dealAmount;
    /** 当日成交订单数（单） */
    private Integer orderCount;
    /** 当日提现金额（元） */
    private BigDecimal withdrawalAmount;
    /** 当日总流水（元）=成交金额 */
    private BigDecimal totalFlow;
    /** 操作时间（查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}