package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RiderNearbyOrderVO {
    // 订单核心字段
    private Integer orderId;
    private String orderNum;
    private String orderAddress; // 订单收货地址
    private String outUserName;  // 买家姓名
    private String contactTel;   // 买家联系方式

    // 商家核心字段
    private Integer merchantId;
    private String merchantName;
    private String merchantAddress; // 商家地址
    private String manager; // 商家店长/昵称
    private String tel;     // 商家联系方式

    // 配送费相关
    private BigDecimal perKmFee; // 每公里配送费
    private BigDecimal timeFee;  // 时段费
    private BigDecimal distance; // 商家→订单地址的距离（公里）
    private BigDecimal totalDeliveryFee; // 总配送费

    // Redis关联字段
    private String orderEstimate;
}