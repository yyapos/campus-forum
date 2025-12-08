package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.GoodsDao;
import com.shenkong.entity.Goods;
import com.shenkong.service.GoodsService;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import com.shenkong.util.UploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.math.BigDecimal;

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

        String goodsPictureUrl = null;
        if (goods.getImg() != null && !goods.getImg().isEmpty()) {
            // 上传图片并获取访问路径
            goodsPictureUrl = uploadUtil.uploadAvatar(goods.getImg());
            goods.setGoodsPicture(goodsPictureUrl);
        } else {
            return Result.error("没有图片");
        }

        int insertCount = goodsDao.insert(goods);
        if (insertCount > 0) {

            return Result.success();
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
}


