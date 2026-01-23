package com.shenkong.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderCreateDTO {
    private Integer outUserId;          // 用户ID
    private String pickName;            // 取件人姓名
    private String pickAddress;         // 取件地址
    private String pickTel;             // 取件人电话
    private String receiveName;         // 收件人姓名
    private String receiveAddress;      // 收件地址
    private String receiveTel;          // 收件人电话
    private String serviceName;         // 订单类型
    private String detailinfo;          //订单详细信息
    private BigDecimal paymentAmount;   // 付款金额
    private Integer orderDetailsType;   // 订单类型（0帮我送1帮我取）
}