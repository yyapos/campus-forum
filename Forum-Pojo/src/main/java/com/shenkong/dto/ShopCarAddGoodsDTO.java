package com.shenkong.dto;

import lombok.Data;

import java.util.List;

@Data
public class ShopCarAddGoodsDTO {
    // 外部用户ID
    private Integer outUserId;

    // 商家ID (用于确定加入哪个商家的子购物车)
    private Integer merchantId;

    // 商品ID
    private Integer goodsId;

    // 规格ID
    private List<Integer> modelIds;

    // 添加数量
    private Integer quantity;
}