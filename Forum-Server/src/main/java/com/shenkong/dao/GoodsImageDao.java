package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.GoodsImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GoodsImageDao extends BaseMapper<GoodsImage> {
    /**
     * 根据商品ID和图片类型查询图片
     */
    List<GoodsImage> selectByGoodsIdAndType(@Param("goodsId") Integer goodsId, @Param("imageType") String imageType);

    /**
     * 逻辑删除商品图片
     */
    int deleteByGoodsId(@Param("goodsId") Integer goodsId, @Param("imageType") String imageType);
}