package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ShopCarVO {
    private Long shopcarId;
    private Integer merchantId;
    private String merchantName;
    private String merchantAddress;
    private BigDecimal minOrderAmount; // 商家起送价
    private BigDecimal goodsTotal; // 子购物车选中总价
    private String isReachMinOrder; // 是否达标

    // 该商家下的商品列表
    private List<ShopCarItemVO> items;

    // --- 新增：营业状态相关字段 ---
    private String isopen;      // 商家营业开关：0否1是
    private java.time.LocalTime opentime;  // 营业开始时间
    private java.time.LocalTime closetime; // 营业结束时间
}