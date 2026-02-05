package com.shenkong.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.GoodsModelDao;
import com.shenkong.entity.GoodsModel;
import com.shenkong.service.GoodsModelService;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class GoodsModelServiceImpl extends ServiceImpl<GoodsModelDao, GoodsModel> implements GoodsModelService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> saveGoodsModels(Integer goodsId, List<Integer> modelIds) {
        if (goodsId == null || modelIds == null || modelIds.isEmpty()) {
            return Result.error("商品ID或型号ID不能为空");
        }
        // 先删除原有关联
        baseMapper.deleteByGoodsId(goodsId);
        // 批量插入新关联
        List<GoodsModel> goodsModels = new ArrayList<>();
        for (Integer modelId : modelIds) {
            GoodsModel goodsModel = new GoodsModel();
            goodsModel.setGoodsId(goodsId);
            goodsModel.setModelId(modelId);
            goodsModels.add(goodsModel);
        }
        boolean save = saveBatch(goodsModels);
        return save ? Result.success(goodsModels.size()) : Result.error("型号关联保存失败");
    }

    @Override
    public List<Integer> getModelIdsByGoodsId(Integer goodsId) {
        return baseMapper.selectModelIdsByGoodsId(goodsId);
    }

    @Override
    public Result<Integer> deleteByGoodsId(Integer goodsId) {
        int count = baseMapper.deleteByGoodsId(goodsId);
        return Result.success(count);
    }
}