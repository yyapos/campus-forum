package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RiderNearbyOrderVO {
    // 订单Id
    private Integer orderId;
    // 订单编号
    private String orderNum;
    // 订单收货地址
    private String orderAddress;
    // 买家姓名
    private String outUserName;
    // 买家联系方式
    private String contactTel;
    //商家Id
    private Integer merchantId;
    //商家名称
    private String merchantName;
    // 商家地址
    private String merchantAddress;
    // 商家联系方式
    private String tel;
    // 每公里配送费
    private BigDecimal perKmFee;
    // 时段费
    private BigDecimal timeFee;
    // 商家→订单地址的距离（公里）
    private BigDecimal distance;
    // 总配送费
    private BigDecimal totalDeliveryFee;
    // Redis关联字段
    private String orderEstimate;
    //平台配送费
    private BigDecimal profitDifference;
}