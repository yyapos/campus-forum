package com.shenkong.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 合伙人端：订单列表项视图对象
 * 用于展示合伙人下属商家的订单明细及分润情况
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartnerOrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    // 订单号
    private String orderNum;

    // 订单状态文本 (例如：已完成)
    private String statusText;

    // === 商家信息 ===
    // 商家名称
    private String merchantName;
    // 商家地址 (取件/出餐地址)
    private String merchantAddress;
    // 商家联系电话
    private String merchantTel;

    // === 收货信息 ===
    // 收件地址 (送达地址)
    private String receiveAddress;
    // 收件人姓名
    private String receiveName;
    // 收件人电话
    private String receiveTel;

    // === 时间信息 ===
    // 下单时间
    private String orderTime;
    // 送达时间 (完成时间)
    private String finishTime;

    // === 收益明细 (本单收益) ===
    // 商家收益金额
    private BigDecimal merchantProfit;
    // 合伙人收益金额
    private BigDecimal partnerProfit;
}