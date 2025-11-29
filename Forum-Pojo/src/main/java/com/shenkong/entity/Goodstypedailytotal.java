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
 * @TableName t_goodstypedailytotal
 */
@TableName(value ="t_goodstypedailytotal")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Goodstypedailytotal {
    /**
     * 品类销售Id
     */
    @TableId(value="goodsTypeStatId",type = IdType.AUTO)
    private Integer goodsTypeStatId;

    /**
     * 统计时间
     */
    private LocalDateTime statDate;

    /**
     * 品类Id
     */
    private Integer goodsTypeId;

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