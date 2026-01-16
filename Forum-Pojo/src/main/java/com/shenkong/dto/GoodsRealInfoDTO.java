package com.shenkong.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 联查商品实时信息的DTO，用于在Mapper中接收SQL结果
 */
@Data
public class GoodsRealInfoDTO {
    // 实时价格（可能是商品价或型号价）
    private BigDecimal realPrice;

    // 商品类型ID
    private Integer goodsTypeId;

    // 商品主表上架状态 (t_goods.shelfStatus)
    private String goodsShelfStatus;

    // 商品型号状态 (t_model.status)
    private String goodsModelStatus;
}