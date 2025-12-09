package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 服务人员多年流水VO
 */
@Data
public class StaffMultiYearFlowVO {
    /** 统计年份（yyyy） */
    private String statYear;
    /** 服务人员名称 */
    private String serviceStaffName;
    /** 年度成交总金额（元） */
    private BigDecimal annualDealAmount;
    /** 年度成交订单总数（单） */
    private Integer annualOrderCount;
    /** 年度提现总金额（元） */
    private BigDecimal annualWithdrawalAmount;
    /** 年度总流水（元）=年度成交金额 */
    private BigDecimal annualTotalFlow;
    /** 操作时间（查询时间） */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime operateTime;
}