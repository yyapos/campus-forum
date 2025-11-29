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
 * @TableName t_platformdailytotal
 */
@TableName(value ="t_platformdailytotal")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Platformdailytotal {
    /**
     * 平台流水Id
     */
    @TableId(value="platformstatId",type = IdType.AUTO)
    private Integer platformstatId;

    /**
     * 日期
     */
    private LocalDateTime statDate;

    /**
     * 当日打款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 当日提现金额
     */
    private BigDecimal withdrawalAmount;

    /**
     * 当日流水
     */
    private BigDecimal flowAmount;

    /**
     * 当日成交金额
     */
    private BigDecimal dealAmount;

    /**
     * 当日服务收益
     */
    private BigDecimal serviceIncome;

    /**
     * 当日成交订单数
     */
    private Integer orderCount;
}