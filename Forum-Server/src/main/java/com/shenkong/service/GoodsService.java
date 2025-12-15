package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Model;
import com.shenkong.entity.ModelType;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/4  9:37
 * @Version: 1.0
 */
@Service
public interface GoodsService {
    Result<Integer> addGoods(Goods goods) throws IOException;

    Result<IPage<Goods>> getGoodsList(Integer pageNum, Integer pageSize, String goodsName,String shelfStatus,String status);

    Result<Integer> deleteGoods(int goodsId);

    Result<Integer> changeGoodsShelfStatus(Integer goodsId,String shelfStatus);

    Result<Integer> insertModel(Model model);

    Result<List<Model>> getAlltModel();

    Result<Integer> updateModel(Model model);

    Result<Integer> insertModelType(ModelType modeltype);

    Goods showGoods(Integer id);



    /**
     * 通过商品类型id查询商品信息
     * @param goodsTypeId 商品类型id
     * @return 商品信息列表
     */
    Result<List<Goods>> getGoodsListByTypeId(Integer goodsTypeId);

    /**
     * 通过商户id查询商品信息
     * @param merchantId 商户id
     * @return 商品信息
     */
    Result<List<Goods>> getGoodsListByMerchantId(Integer merchantId);

    Result<Integer> updateGoods(Goods goods);
}
