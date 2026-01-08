package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RiderSendVO {
    private Integer orderId; // 订单ID
    private String riderOrderNum; // 骑手订单编号
    private String outUserName; // 买家姓名
    private String address; // 买家地址
    private String contactTel; // 买家联系方式
    private BigDecimal riderProfit; // 骑手收益
    private BigDecimal timeFee; // 时段费
    private BigDecimal distance; // 骑手到买家的实际距离
    private BigDecimal feeDifference; // 骑手收益 - 时段费
}