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
     * 订单信息
     */
    private String serviceId;

    /**
     * 下单时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime orderTime;

    /**
     * 付款金额
     */
    private BigDecimal paymentAmount;

    /**
     * 外部用户Id
     */
    private Integer outUserId;

    /**
     * 买家地址
     */
    private String address;

    /**
     * 订单状态
     */
    private String orderStatus;
    /**
     * 服务人员Id
     */
    private String serviceStaffId;
    /**
     * 商家Id
     */
    private Integer merchantId;
    /**
     * 是否删除(0否1是)
     */
    private String delflag;
    // 对应t_services.serviceName
    @TableField(exist = false)
    private String serviceName;
    // 对应t_outuser（普通用户）的outUserName
    @TableField(exist = false)
    private String outUserName;
    // 对应t_dictionary（订单组）的dictionaryName
    @TableField(exist = false)
    private String orderStatusName;
    // 对应t_outuser（服务人员）的outUserName
    @TableField(exist = false)
    private String serviceStaffName;
    // 关联t_merchant.merchantName
    @TableField(exist = false)
    private String merchantName;
    @TableField(exist = false)
    private Integer dkey;
    @TableField(exist = false)
    private String dictionaryName;
}