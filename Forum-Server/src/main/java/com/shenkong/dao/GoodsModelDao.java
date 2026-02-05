package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.GoodsModel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface GoodsModelDao extends BaseMapper<GoodsModel> {
    // 根据商品ID删除关联（逻辑删除）
    int deleteByGoodsId(@Param("goodsId") Integer goodsId);
    // 根据商品ID查询关联的型号ID
    List<Integer> selectModelIdsByGoodsId(@Param("goodsId") Integer goodsId);
}