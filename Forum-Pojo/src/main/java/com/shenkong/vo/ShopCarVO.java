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
}