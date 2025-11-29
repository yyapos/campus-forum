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
 * @TableName t_order
 */
@TableName(value ="t_order")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    /**
     * 订单Id
     */
    @TableId(value="orderId",type = IdType.AUTO)
    private Integer orderId;

    /**
     * 订单编号
     */
    private String orderNum;

    /**
     * 订单信息
     */
    private String orderInformation;

    /**
     * 下单时间
     */
    private LocalDateTime orderTime;

    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 用户Id
     */
    private Integer userId;

    /**
     * 买家地址
     */
    private String address;

    /**
     * 订单状态
     */
    private String orderStatus;

    /**
     * 商家Id
     */
    private Integer merchantId;

    /**
     * 服务人员Id
     */
    private Integer serviceStaffId;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;
}