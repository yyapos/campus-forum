package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class RiderOrderDetailVO {
    //订单ID
    private Integer orderId;
    //骑手订单号
    private String riderOrderNum;
    //骑手到商家的实际距离
    private BigDecimal distance;
    //骑手收益
    private BigDecimal riderProfit;
    //商家名称
    private String merchantName;
    //商家地址
    private String merchantAddress;
    //商家负责人
    private String merchantManager;
    //商家电话
    private String merchantTel;
    //时段配送费
    private BigDecimal timeFee;
    //收益差值
    private BigDecimal profitDifference;
}