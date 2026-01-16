package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 个人某天流水汇总VO
 */
@Data
public class StaffDaySingleFlowVO {
    /** 统计日期（yyyy-MM-dd） */
    private String statDate;

    /** 服务人员名称 */
    private String serviceStaffName;

    /** 当日成交金额 */
    private BigDecimal dealAmount = BigDecimal.ZERO;

    /** 当日订单数 */
    private Integer orderCount = 0;

    /** 当日提现金额 */
    private BigDecimal withdrawalAmount = BigDecimal.ZERO;

    /** 当月总流水（该人员当月dealAmount总和） */
    private BigDecimal totalFlow = BigDecimal.ZERO;

    /** 操作时间（查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}