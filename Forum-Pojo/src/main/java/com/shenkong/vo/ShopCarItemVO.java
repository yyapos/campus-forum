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
    private Integer modelId;
    private String modelName;
    private BigDecimal price; // 购买时的单价
    private Integer quantity;
    private String ischeck;
    private String goodsStatus; // 0上架 1下架
    private String modelStatus; // 0上架 1下架
}