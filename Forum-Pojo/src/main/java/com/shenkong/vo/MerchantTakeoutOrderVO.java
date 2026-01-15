package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商家端外卖订单展示 VO
 */
@Data
public class MerchantTakeoutOrderVO {
    // --- 基础信息 ---
    private Integer orderId;
    private String orderNum; // 订单号码
    private String orderTime; // 下单时间

    // --- 状态与时间 ---
    private String orderStatus; // 后台实际状态码 (3, 6, 7, 4)
    private String statusText; // 状态描述文字 (待出餐/待取货/配送中/已完成)
    private String deliveryTimeRange; // 对应原型图顶部的：00: 34-01: 04之间送达

    // --- 收货人信息 (已根据 t_order 表结构修正字段名) ---
    private String receiveAddress; // 对应表字段 address (买家地址)
    private String outUserName;    // 对应表字段 outUserName (买家姓名)
    private String contactTel;     // 对应表字段 contactTel (下单用户联系方式快照)

    // --- 骑手信息 (需关联 t_rider_order 表判定) ---
    private Boolean hasRider; // 是否有骑手接单标识
    private String riderName; // 骑手姓名 (来自 t_rider_order.riderName)
    private String riderStatusText; // 底部显示的文字逻辑 (如：出餐已完成，等待骑手取货)

    // --- 商品预览与金额 ---
    private Integer totalGoodsCount; // 商品共计件数
    private BigDecimal estimatedIncome; // 预计收入，对应表字段 merchantProfit

    // --- 商品详情列表 (用于“展开完整信息”) ---
    private List<TakeoutOrderItemVO> goodsItems; // 包含菜品名、数量、单价
}