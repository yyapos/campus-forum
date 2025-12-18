package com.shenkong.dto;

import lombok.Data;
import java.util.List;

@Data
public class ShopCarBatchDTO {
    // 要操作的商品项ID集合
    private List<Long> itemIds;
    // 目标选中状态 (0或1，仅用于批量选中接口)
    private String ischeck;
}