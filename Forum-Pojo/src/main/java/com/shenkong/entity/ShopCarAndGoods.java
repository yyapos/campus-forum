package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 购物车商品项实体类
 * 对应表：t_shopcar_goods
 */
@TableName(value ="t_shopcar_goods")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopCarAndGoods {

    // 购物车中物品的id (主键)
    @TableId(value="itemId",type = IdType.AUTO)
    private Long itemId;

    // 子购物车id (外键，关联 t_shopcar.shopcarId)
    private Long shopcarId;

    // 商品id
    private Integer goodsId;

    // 商品类型id
    private Integer goodsTypeId;

    // 商品型号/规格id (关键字段，用于区分同商品不同规格)
    private String modelIds;

    // 商品加入时的价格快照
    private BigDecimal priceAtAddition;

    // 商品数量
    private Integer quantity;

    // 购物车商品选中状态（0否1是,默认1）
    private String ischeck;

    // 校验商品型号的上下架状态
    private String modelStatus;

    // 商品的上下架状态
    private String goodsStatus;
}