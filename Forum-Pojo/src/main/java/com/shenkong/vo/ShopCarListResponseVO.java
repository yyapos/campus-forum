package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ShopCarListResponseVO {
    // 主购物车总金额 (所有选中商品的总价)
    private BigDecimal totalAmount;

    // 商家购物车列表
    private List<ShopCarVO> merchantCarts;
}