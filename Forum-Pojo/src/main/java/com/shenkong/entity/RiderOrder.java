package com.shenkong.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RiderOrder {
    // 骑手订单Id
    private Integer riderOrderId;
    // 骑手ID
    private Integer riderId;
    // 骑手姓名
    private String riderName;
    // 订单信息
    private String serviceName;
    // 订单编号
    private String riderOrderNum;
    // 配送地址
    private String address;
    // 用户下单时间
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime orderTime;
    // 用户联系方式
    private String outUserTel;
    // 骑手联系方式
    private String riderTel;
    // 骑手收益
    private BigDecimal riderProfit;
    // 配送状态
    private String status;
    // 翻译后的状态名称
    private String statusName;
    //完成订单的时间
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime completeTime;
}
