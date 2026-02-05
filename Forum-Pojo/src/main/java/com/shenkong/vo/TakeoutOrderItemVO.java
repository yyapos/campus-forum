package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TakeoutOrderItemVO {
    private Integer goodsId;          // 对应 t_order_item.goodsId
    private String goodsName;         // 对应 t_order_item.goodsName
    private String goodsPicture;      // 关联 t_goods.goodsPicture 获取图片
    private String specInfo;          // 关联 t_model.modelName 获取规格信息
    private Integer goodsNum;         // 对应 t_order_item.goodsNum (数量)
    private BigDecimal goodsPrice;    // 下单时的单价
    private String modelIds;
}