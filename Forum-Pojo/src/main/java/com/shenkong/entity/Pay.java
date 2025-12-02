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
 * @TableName t_pay
 */
@TableName(value ="t_pay")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pay {
    /**
     * 支付Id
     */
    @TableId(value="payId",type = IdType.AUTO)
    private Integer payId;

    /**
     * 用户Id
     */
    private Integer userId;

    /**
     * 打款账户
     */
    private String paymentAccount;

    /**
     * 打款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 收款账户
     */
    private String receiveAccount;

    /**
     * 支付日期
     */
    private LocalDateTime payTime;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;

    private String tel;

    private String payName;
}