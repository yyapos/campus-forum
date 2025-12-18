package com.shenkong.dto;

import lombok.Data;

@Data
public class ShopCarAddGoodsDTO {
    // 外部用户ID
    private Integer outUserId;

    // 商家ID (用于确定加入哪个商家的子购物车)
    private Integer merchantId;

    // 商品ID
    private Integer goodsId;

    // 规格ID (必填，如果没有规格则为0或特定默认值，视业务而定)
    private Integer modelId;

    // 添加数量
    private Integer quantity;
}