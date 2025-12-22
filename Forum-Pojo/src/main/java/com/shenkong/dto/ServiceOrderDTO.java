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

    // === UI展示字段 (对应截图内容) ===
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

    private String serviceName;       // 服务详细信息 (备注)

    private BigDecimal weight;        // 重量

    // 体积相关 (数据库原始字段)
    private BigDecimal dlength;
    private BigDecimal width;
    private BigDecimal height;

    private String volumeString;      // 拼接后的体积字符串 (如: 10cm*10cm*10cm) (Service层处理)

    private BigDecimal serviceProfit; // 价格 (红色数字)
}