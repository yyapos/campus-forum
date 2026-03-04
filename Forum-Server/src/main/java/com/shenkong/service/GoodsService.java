package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Goodstype;
import com.shenkong.entity.Model;
import com.shenkong.entity.ModelType;
import com.shenkong.util.Result;
import com.shenkong.vo.GoodsInfoVo;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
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

    Result<IPage<Goods>> getGoodsList(Integer pageNum, Integer pageSize, String goodsName,String shelfStatus,String status,Integer merchantId);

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
     * 通过商户id查询商品列表（包含分类、主图、规格及其价格等完整详细信息）
     * 仅返回审核通过(status=2)且上架的商品
     * @param merchantId 商户id
     * @return 包含 GoodsInfoVo 的结果封装
     */
    Result<List<GoodsInfoVo>> getGoodsListByMerchantId(Integer merchantId);

    Result<Integer> updateGoods(Goods goods);

    Result<List<Goodstype>> getGoodsTypes(Integer merchantId);


}
