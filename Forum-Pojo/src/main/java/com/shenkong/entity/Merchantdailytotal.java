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
 * @TableName t_merchantdailytotal
 */
@TableName(value ="t_merchantdailytotal")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Merchantdailytotal {
    /**
     * 商家流水Id
     */
    @TableId(value="merchantStatId",type = IdType.AUTO)
    private Integer merchantStatId;

    /**
     * 日期
     */
    private LocalDateTime statDate;

    /**
     * 商家Id
     */
    private Integer merchantId;

    /**
     * 当日成交金额
     */
    private BigDecimal dealAmount;

    /**
     * 当日成交订单数
     */
    private Integer orderCount;

    /**
     * 当日打款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 当日流水
     */
    private BigDecimal flowAmount;

    /**
     * 操作时间
     */
    private LocalDateTime operationTime;
}