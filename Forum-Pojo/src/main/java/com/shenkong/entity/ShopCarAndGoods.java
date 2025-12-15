package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;

@TableName(value ="t_shopcar_goods")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopCarAndGoods {
    // 购物车中物品的id
    @TableId(value="shopcarId",type = IdType.AUTO)
    private BigInteger itemId;
    // 子购物车id
    private BigInteger shopcarId;
    // 商品id
    private Integer goodsId;
    // 商品类型id
    private Integer goodsTypeId;
    // 商品价格快照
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
