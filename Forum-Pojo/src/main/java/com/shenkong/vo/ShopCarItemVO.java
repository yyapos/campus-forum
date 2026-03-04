package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ShopCarItemVO {
    private Long itemId;
    private Long shopcarId;
    private Integer goodsId;
    private String goodsName;
    private String goodsPicture;
    private String modelIds;
    private String modelName;
    private BigDecimal price; // 购买时的单价
    private Integer quantity;
    private String ischeck;
    private String goodsStatus; // 0上架 1下架
    private String modelStatus; // 0上架 1下架


    // 是否单一类型 (对应 t_goods.model)
    private String model;
    // 收益类型 (对应 t_goods.getMoneyType: 0固定金额, 1按比例)
    private Integer getMoneyType;
    // 服务商家收益 (对应 t_goods.merchantEarning: 固定金额模式下使用)
    private BigDecimal merchantEarning;
    // 合伙人收益 (对应 t_goods.partnerEarning: 固定金额模式下使用)
    private BigDecimal partnerEarning;
    // 商品费率 (对应 t_goods.rate: 按比例模式下使用)
    private BigDecimal rate;
    // 分类信息字段
    private Integer goodsTypeId;
    private String goodsTypeName;
}