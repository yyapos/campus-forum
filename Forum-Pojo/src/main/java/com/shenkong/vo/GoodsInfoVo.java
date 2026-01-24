package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class GoodsInfoVo {
    // t_goods 表字段 (转换为驼峰)
    private Integer goodsId;
    private String goodsName;
    private String goodsPicture;
    private BigDecimal price;
    private String sellingPoint;
    private String graphicDetails;
    private String shelfStatus;
    private Integer sort;
    private String model;
    private Integer goodsTypeId;
    private Integer getMoneyType;
    private BigDecimal rate;
    private BigDecimal merchantEarning;
    private BigDecimal partnerEarning;

    // 关联表字段
    private String typeName;
    private Integer merchantId;
    private String merchantName;

    // 聚合集合
    private List<String> detailImages;
    private List<TypeModelVo> specificationList;

    @Data
    public static class TypeModelVo {
        private Integer modelTypeId;
        private String modelTypeName;
        private List<ModelDetail> modelDetails;
    }

    @Data
    public static class ModelDetail {
        private Integer modelId;
        private String modelName;
        private BigDecimal modelPrice;
    }
}