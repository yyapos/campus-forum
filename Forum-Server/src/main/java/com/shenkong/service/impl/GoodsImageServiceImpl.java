package com.shenkong.service.impl;

import com.shenkong.dao.GoodsImageDao;
import com.shenkong.entity.GoodsImage;
import com.shenkong.service.GoodsImageService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GoodsImageServiceImpl implements GoodsImageService {

    @Autowired
    private GoodsImageDao goodsImageDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> saveGoodsImages(Integer goodsId, List<String> imageUrls, String imageType) {
        if (goodsId == null || imageUrls == null || imageUrls.isEmpty()) {
            return Result.error("商品ID或图片路径不能为空");
        }
        // 先删除原有同类型图片
        goodsImageDao.deleteByGoodsId(goodsId, imageType);
        // 批量插入新图片
        List<GoodsImage> images = new ArrayList<>();
        for (int i = 0; i < imageUrls.size(); i++) {
            GoodsImage image = new GoodsImage();
            image.setGoodsId(goodsId);
            image.setImageUrl(imageUrls.get(i));
            image.setImageType(imageType);
            image.setSort(i); // 按上传顺序排序
            image.setDelflag("0");
            images.add(image);
        }
        int count = 0;
        for (GoodsImage img : images) {
            count += goodsImageDao.insert(img);
        }
        return Result.success(count);
    }

    @Override
    public String getMainImage(Integer goodsId) {
        List<GoodsImage> images = goodsImageDao.selectByGoodsIdAndType(goodsId, "main");
        return images.isEmpty() ? null : images.get(0).getImageUrl();
    }

    @Override
    public List<String> getDetailImages(Integer goodsId) {
        List<GoodsImage> images = goodsImageDao.selectByGoodsIdAndType(goodsId, "detail");
        List<String> urls = new ArrayList<>();
        for (GoodsImage img : images) {
            urls.add(img.getImageUrl());
        }
        return urls;
    }

    @Override
    public Result<Integer> deleteGoodsImages(Integer goodsId, String imageType) {
        int count = goodsImageDao.deleteByGoodsId(goodsId, imageType);
        return Result.success(count);
    }
}