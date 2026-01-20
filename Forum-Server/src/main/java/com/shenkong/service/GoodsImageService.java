package com.shenkong.service;

import com.shenkong.entity.GoodsImage;
import com.shenkong.util.Result;

import java.util.List;

public interface GoodsImageService {
    /**
     * 批量保存商品图片
     */
    Result<Integer> saveGoodsImages(Integer goodsId, List<String> imageUrls, String imageType);

    /**
     * 获取商品主图
     */
    String getMainImage(Integer goodsId);

    /**
     * 获取商品详情图列表
     */
    List<String> getDetailImages(Integer goodsId);

    /**
     * 删除商品图片（逻辑删除）
     */
    Result<Integer> deleteGoodsImages(Integer goodsId, String imageType);
}