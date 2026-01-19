package com.shenkong.vo;

import lombok.Data;

@Data
public class OrderDetailsCreateVO {
    private Integer sendOrderDetailsId; // 订单详情ID
    private String serviceName;         // 服务名称
    private String detailinfo;          // 订单详细信息
}