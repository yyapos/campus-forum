package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手订单详情信息
 */
@Data
public class RiderOrderDetailInfoVO {
    // 骑手订单ID
    private Integer riderOrderId;
    // 配送地址
    private String address;
    // 骑手姓名
    private String riderName;
    // 骑手联系方式
    private String riderTel;
    // 订单编号
    private String riderOrderNum;
    // 订单完成时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime completeTime;
    // 骑手收益
    private BigDecimal riderProfit;
    // 买家姓名
    private String outUserName;
    // 买家联系方式
    private String contactTel;
    // 订单信息/服务名称
    private String serviceName;
    // 支付方式
    private String payMethod = "在线支付";
    // 时段费
    private BigDecimal timeFee;
    // 骑手收益 - 时段费
    private BigDecimal profitDifference;
}