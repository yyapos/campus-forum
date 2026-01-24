package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 服务大厅待接单列表专用 DTO
 * 用于整合 t_order 和 t_order_details 的数据供前端展示
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceOrderDTO {
    // === 核心关联字段 ===
    private Integer orderId; // 订单ID，用于接单操作

    // === UI展示字段  ===
    private Integer orderDetailsType; // 原始类型：0/1
    private String typeText;          // 转换后文本：帮我送/帮我取 (Service层处理)

    private String orderTime;         // 发布时间 (SQL中已格式化)

    // 取件/发件信息
    private String pickName;
    private String pickAddress;
    private String pickTel;

    // 收件/送达信息
    private String receiveName;
    private String receiveAddress;
    private String receiveTel;

    private String serviceName;       // 服务类型名
    private String detailinfo;   // 订单详情信息

    private BigDecimal serviceProfit; // 价格 (红色数字)

    private String orderStatus;  // 对应数据库中的状态码 (1, 2, 3, 4)
    private String statusText;   // 对应显示的文字：服务中、等待用户支付等
}