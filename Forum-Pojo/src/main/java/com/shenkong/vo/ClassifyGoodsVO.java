package com.shenkong.vo;

import lombok.Data;

/**
 * @Author 写你的名字
 * @Date 2026/1/16 下午5:16 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class ClassifyGoodsVO {
    private Integer merchantId;
    private Integer goodsId;
    private String goodsName;
    private String goodsPicture;
    private String distants;
    private String times;
}
