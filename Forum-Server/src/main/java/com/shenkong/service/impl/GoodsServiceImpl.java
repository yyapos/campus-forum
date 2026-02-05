package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.GoodsDao;
import com.shenkong.dao.ModelDao;
import com.shenkong.dao.ModelTypeDao;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Model;
import com.shenkong.entity.ModelType;
import com.shenkong.service.GoodsService;
import com.shenkong.util.Result;
import com.shenkong.util.UploadUtil;
import com.shenkong.vo.GoodsInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.RequestBody;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/4  9:37
 * @Version: 1.0
 */
@Service
public class GoodsServiceImpl implements GoodsService {

    @Autowired
    private UploadUtil uploadUtil;

    @Autowired
    private GoodsDao goodsDao;

    @Autowired
    private ModelDao modelDao;

    @Autowired
    private ModelTypeDao modelTypeDao;

    @Override
    public Result<Integer> addGoods(Goods goods) throws IOException {
        if (!StringUtils.hasText(goods.getGoodsName())) {
            return Result.error("商品名称不能为空");
        }
        if (goods.getPrice() == null || goods.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("商品单价必须大于0");
        }
        if (goods.getMerchantEarning() == null) {
            goods.setMerchantEarning(BigDecimal.ZERO);
        }
        if (goods.getPartnerEarning() == null) {
            goods.setPartnerEarning(BigDecimal.ZERO);
        }
        Integer merchantId = goods.getMerchantId();
        if (merchantId == null) {
            return Result.error("请选择商家");
        }

        String goodsPictureUrl = null;
        if (goods.getImg() != null && !goods.getImg().isEmpty()) {
            // 上传图片并获取访问路径
            goodsPictureUrl = uploadUtil.uploadAvatar(goods.getImg());
            goods.setGoodsPicture(goodsPictureUrl);
        }

        int insertCount = goodsDao.insert(goods);
        Integer goodsId = goods.getGoodsId();
        goodsDao.addGoodsAndMerchant(goodsId,merchantId);
        if (insertCount > 0) {

            return Result.success(goodsId);
        } else {
            return Result.error("商品入库失败");
        }
    }

    @Override
    public Result<IPage<Goods>> getGoodsList(Integer pageNum, Integer pageSize, String goodsName,String shelfStatus,String status) {
        Page<Goods> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Goods> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goods::getDelflag, "0");
        if (StringUtils.hasText(goodsName)) {
            queryWrapper.like(Goods::getGoodsName, goodsName);
        }
        if (StringUtils.hasText(shelfStatus)){
            queryWrapper.like(Goods::getShelfStatus,shelfStatus);
        }

        if(StringUtils.hasText(status)){
            queryWrapper.like(Goods::getShelfStatus,status);
        }
        queryWrapper.orderByAsc(Goods::getSort);

        IPage<Goods> goodsPage = goodsDao.selectPage(page, queryWrapper);
        goodsPage.getRecords().forEach(goods -> {
            goods.setTypeName(this.goodsDao.getType(goods.getGoodsId()));
        });
        return Result.success(goodsPage);
    }

    @Override
    public Result<Integer> deleteGoods(int goodsId) {
        LambdaUpdateWrapper<Goods> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Goods::getDelflag,"1")
                .eq(Goods::getGoodsId,goodsId);
        return Result.success(this.goodsDao.update(lambdaUpdateWrapper));
    }

    @Override
    public Result<Integer> changeGoodsShelfStatus(Integer goodsId,String shelfStatus) {
        LambdaUpdateWrapper<Goods> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Goods::getShelfStatus,shelfStatus)
                .eq(Goods::getGoodsId,goodsId);
        return Result.success(this.goodsDao.update(lambdaUpdateWrapper));
    }

    @Override
    public Result<Integer> insertModel(Model model) {
        int insert = this.modelDao.insert(model);
        return Result.success(insert);
    }

    @Override
    public Result<List<Model>> getAlltModel() {
        LambdaQueryWrapper<Model> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Model::getDelflag,"0");
        List<Model> models = this.modelDao.selectList(lambdaQueryWrapper);
        return Result.success(models);
    }

    @Override
    public Result<Integer> updateModel(Model model) {
        LambdaUpdateWrapper<Model> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(model.getModelName()),Model::getModelName,model.getModelName())
                .set(model.getModelPrice()!=null&&!model.equals(""),Model::getModelPrice,model.getModelPrice())
                .set(StringUtils.hasText(model.getStatus()),Model::getStatus,model.getStatus())
                .eq(Model::getModelId,model.getModelId());
        int update = this.modelDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<Integer> insertModelType(@RequestBody ModelType modeltype) {
        System.out.println(modeltype);
        int insert = this.modelTypeDao.insert(modeltype);
        List<Integer> ids = modeltype.getModelIds();
        System.out.println(modeltype);
        int i = this.modelTypeDao.insertModelType(modeltype.getModelTypeId(),ids);
        return Result.success(insert);
    }

    @Override
    public Goods showGoods(Integer id) {
        Goods goods = this.goodsDao.showGoods(id);
        List<Integer> modelIds = this.goodsDao.getModel(goods.getModelId());
        goods.setModelTypeList(modelIds);
        // 移除图片相关逻辑，由Controller层调用GoodsImageService组装
        return goods;
    }



    /**
     * 通过商品类型id查询商品信息
     * @param goodsTypeId 商品类型id
     * @return 商品信息
     */
    @Override
    public Result<List<Goods>> getGoodsListByTypeId(Integer goodsTypeId) {
        List<Goods> goodsList = goodsDao.getGoodsListByTypeId(goodsTypeId);

        if (goodsList == null || goodsList.isEmpty()) {
            return Result.success(Collections.emptyList());
        }

        return Result.success(goodsList);
    }


    /**
     * 通过商户id查询商品信息实现
     * 该方法直接调用 DAO 层重写后的多表联查 SQL
     * @param merchantId 商户id
     * @return 商品信息封装结果
     */
    @Override
    public Result<List<GoodsInfoVo>> getGoodsListByMerchantId(Integer merchantId) {
        // 1. 业务参数校验
        if (merchantId == null) {
            return Result.error("商户ID不能为空");
        }
        // 2. 调用 DAO 层进行多表关联查询
        // 该查询已在 XML 中处理了 status='2' 和 delflag='0' 的过滤逻辑
        List<GoodsInfoVo> goodsInfoVoList = goodsDao.getGoodsListByMerchantId(merchantId);
        // 3. 返回数据处理
        if (goodsInfoVoList != null && !goodsInfoVoList.isEmpty()) {
            return Result.success(goodsInfoVoList);
        } else {
            return Result.success(Collections.emptyList());
        }
    }

    @Override
    public Result<Integer> updateGoods(Goods goods) {
        LambdaUpdateWrapper<Goods> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(goods.getGoodsName()),Goods::getGoodsName,goods.getGoodsName())
                .set(goods.getImg()!=null,Goods::getGoodsPicture,goods.getGoodsPicture())
                .set(goods.getPrice()!=null,Goods::getPrice,goods.getPrice())
                .set(goods.getMerchantEarning()!=null,Goods::getMerchantEarning,goods.getMerchantEarning())
                .set(goods.getPartnerEarning()!=null,Goods::getPartnerEarning,goods.getPartnerEarning())
                .set(StringUtils.hasText(goods.getShelfStatus()),Goods::getShelfStatus,goods.getShelfStatus())
                .set(StringUtils.hasText(goods.getStatus()),Goods::getStatus,goods.getStatus())
                .set(goods.getModelId()!=null,Goods::getModelId,goods.getModelId())
                .set(goods.getSort()!=null,Goods::getSort,goods.getSort())
                .set(StringUtils.hasText(goods.getSellingPoint()),Goods::getSellingPoint,goods.getSellingPoint())
                .set(goods.getGraphicDetails()!=null,Goods::getGraphicDetails,goods.getGraphicDetails())
                .set(StringUtils.hasText(goods.getDelflag()),Goods::getDelflag,goods.getDelflag())
                .set(goods.getGoodsTypeId()!=null,Goods::getGoodsTypeId,goods.getGoodsTypeId())
                .set(goods.getRate()!=null,Goods::getRate,goods.getRate())
                .set(goods.getGetMoneyType()!=null,Goods::getGetMoneyType,goods.getGetMoneyType())
                .set(goods.getModel()!=null,Goods::getModel,goods.getModel())
                .eq(Goods::getGoodsId,goods.getGoodsId());
        int update = this.goodsDao.update(lambdaUpdateWrapper);
        return Result.success(update);


    }


}


