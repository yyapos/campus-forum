package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TakeoutOrderDetailVO {
    // 顶部状态栏信息
    private String statusText;        // 根据 orderStatus 匹配字典名称
    private String orderStatus;       // 状态码

    // 收货地址与联系信息
    private String address;           // 对应 t_order.address (含门牌号)
    private String outUserName;       // 对应 t_order.outUserName (收货人)
    private String contactTel;        // 关联 t_outuser_address.contactTel 获取
    private String remark;            // 对应 t_order.serviceName (用户备注)

    // 配送/骑手信息 (虽然 serviceStaffId 为空，但可记录配送端信息)
    private String courierName;       // 配送骑手姓名
    private String courierPhone;      // 骑手联系电话

    // 订单基础流水
    private String orderNum;          // 对应 t_order.orderNum
    private String orderTime;         // 对应 t_order.orderTime
    private String payType;           // 支付方式描述 (如: 在线支付)

    // 商品明细与费用汇总
    private String merchantName;      // 对应 t_order.merchantName
    private List<TakeoutOrderItemVO> goodsItems; // 商品项详情
    private BigDecimal deliveryFee;   // 配送费
    private BigDecimal totalAmount;   // 对应 t_order.paymentAmount (总额)

    private String estimatedTime;
}
