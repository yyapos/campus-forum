package com.shenkong.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 专门用于下拉框展示的简易对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GoodstypeSimpleVO {
    private Integer goodsTypeId;
    private String goodsTypeName;
}