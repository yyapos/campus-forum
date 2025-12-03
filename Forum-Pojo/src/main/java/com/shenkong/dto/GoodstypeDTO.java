package com.shenkong.dto;

import lombok.Data;

import java.util.List;

@Data
public class GoodstypeDTO {

    // 商品分类Id
    private Integer goodsTypeId;
    // 分类名称
    private String goodsTypeName;
    // 排序
    private Integer sort;
    // 状态
    private String status;
    // 上一级
    private Integer preId;
    // 子分类列表
    private List<GoodstypeDTO> children;
}
