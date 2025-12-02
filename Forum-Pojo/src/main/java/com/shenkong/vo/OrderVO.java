package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderVO {
    // 服务人员名称
    private String serviceStaffName;
    // 订单信息
    private String orderInformation;
    // 订单编号
    private String orderNum;
    // 下单时间
    private LocalDateTime orderTime;
    // 付款金额
    private BigDecimal paymentAmount;
    // 买家地址
    private String address;
    // 被服务者姓名
    private String account;
    // 审核状态名称
    private String auditStatusName;
}
