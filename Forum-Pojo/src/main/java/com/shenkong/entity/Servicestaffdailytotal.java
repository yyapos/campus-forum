package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_servicestaffdailytotal
 */
@TableName(value ="t_servicestaffdailytotal")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Servicestaffdailytotal {
    /**
     * 服务流水Id
     */
    @TableId(value="serviceStaffStatId",type = IdType.AUTO)
    private Integer serviceStaffStatId;

    /**
     * 日期
     */
    private LocalDateTime statDate;

    /**
     * 服务人员Id
     */
    private Integer serviceStaffId;

    /**
     * 当日成交金额
     */
    private BigDecimal dealAmount;

    /**
     * 当日成交订单数
     */
    private Integer orderCount;

    /**
     * 当日提现金额
     */
    private BigDecimal withdrawalAmount;

    /**
     * 当日流水
     */
    private BigDecimal flowAmount;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;
}