package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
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
     * 下单时间
     */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime orderTime;

    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;
    /**
     * 买家地址
     */
    private String address;

    /**
     * 订单状态
     */
    private String orderStatus;
    /**
     * 是否删除(0否1是)
     */
    private String delflag;
    /**
     * 服务人员收益
     */
    private BigDecimal serviceProfit;
    /**
     * 合伙人收益
     */
    private BigDecimal partnerProfit;
    /**
     * 平台收益
     */
    private BigDecimal platformProfit;
    /**
     * 商家收益
     */
    private BigDecimal merchantProfit;
    // 被服务者名称
    private String outUserName;
    // 服务人员名称
    private String serviceStaffName;
    // 订单信息
    private String serviceName;
    // 商家名称（非商家订单为空）
    private String merchantName;
    @TableField(exist = false)
    private Integer dkey;
    //订单状态
    @TableField(exist = false)
    private String dictionaryName;
    /**
     * 商家Id（数据库表t_order的merchantId字段）
     */
    private Integer merchantId;

    /**
     * 服务人员Id（数据库表t_order的serviceStaffId字段）
     */
    private Integer serviceStaffId;
    /**
     * 用户ID（数据库表t_order的outUserId字段）
     */
    private Integer outUserId;

    // 下单的联系方式快照
    private String contactTel;

    @TableField(exist = false)
    private String merchantAddress;

    // 订单支付编号
    private String payBatchNum;
}