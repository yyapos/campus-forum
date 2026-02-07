package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.entity.GoodsModel;
import com.shenkong.util.Result;

import java.util.List;

public interface GoodsModelService extends IService<GoodsModel> {
    Result<Integer> saveGoodsModels(Integer goodsId, List<Integer> modelIds);
    List<Integer> getModelIdsByGoodsId(Integer goodsId);
    Result<Integer> deleteByGoodsId(Integer goodsId);

}