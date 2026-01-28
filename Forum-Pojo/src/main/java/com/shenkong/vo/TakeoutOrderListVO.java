package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TakeoutOrderListVO {
    private Integer orderId;          // 对应 t_order.orderId
    private Integer merchantId;
    private String payBatchNum;
    private String merchantName;      // 对应 t_order.merchantName
    private String orderTime;         // 对应 t_order.orderTime (格式化后的字符串)
    private BigDecimal paymentAmount; // 对应 t_order.paymentAmount

    private String estimatedTime;

    // 状态显示
    private String orderStatus;       // 状态码 (1-7)
    private String statusText;        // 实时映射 t_dictionary.dictionaryName (如: 待配送)

    // 商品预览列表 (用于列表页展示商品摘要)
    private List<TakeoutOrderItemVO> goodsItems;
}
