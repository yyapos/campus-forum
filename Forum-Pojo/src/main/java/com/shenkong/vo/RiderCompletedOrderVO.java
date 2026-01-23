package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RiderCompletedOrderVO {
    //骑手订单ID
    private Integer riderOrderId;
    //骑手订单编号
    private String riderOrderNum;
    //配送耗时
    private String deliveryTimeDesc;
    //商家名称
    private String merchantName;
    //买家地址
    private String address;
    //骑手收益
    private BigDecimal riderProfit;
    //时段费
    private BigDecimal timeFee;
    //收益差值
    private BigDecimal profitDifference;
}