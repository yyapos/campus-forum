package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 订单明细传输对象
 * 用于封装从购物车迁移到订单明细的数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemDTO {

    // 订单明细Id (自增)
    private Integer orderItemId;

    // 关联订单Id
    private Integer orderId;

    // 商品Id
    private Integer goodsId;

    // 商品名称
    private String goodsName;

    /**
     */
    private String modelIds;

    // 商品分类Id
    private Integer goodsTypeId;

    // 商品数量
    private Integer goodsNum;

    /**
     * 商品单价
     * 注意：此处存储的是加入购物车时“基础价 + 多个规格加价”的总和快照
     */
    private BigDecimal price;

    // 分类名称
    private String goodsTypeName;
}