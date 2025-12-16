package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shenkong.dao.ShopCarAndGoodsDao;
import com.shenkong.dao.ShopCarDao; // 需要注入这个来查子购物车ID
import com.shenkong.dto.GoodsRealInfoDTO;
import com.shenkong.dto.ShopCarAddGoodsDTO;
import com.shenkong.dto.ShopCarBatchDTO;
import com.shenkong.entity.ShopCarAndGoods;
import com.shenkong.service.ShopCarAndGoodsService;
import com.shenkong.service.ShopCarService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigInteger;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ShopCarAndGoodsServiceImpl implements ShopCarAndGoodsService {

    @Autowired
    private ShopCarAndGoodsDao shopCarAndGoodsDao;
    @Autowired
    private ShopCarService shopCarService;
    @Autowired
    private ShopCarDao shopCarDao; // 新增注入，用于清空购物车时查找ID


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> addGoodsToCart(ShopCarAddGoodsDTO dto) {
        // 1. 基础参数校验
        if (dto.getQuantity() == null || dto.getQuantity() == 0) return Result.error("数量变动不能为0");
        if (dto.getGoodsId() == null || dto.getMerchantId() == null || dto.getOutUserId() == null) return Result.error("请求参数不完整");

        // 2. 获取/创建子购物车ID
        Result<BigInteger> cartResult = shopCarService.ensureSubCartExists(dto.getOutUserId(), dto.getMerchantId());
        if (cartResult.getCode() != 200) {
            return Result.error("购物车初始化失败：" + cartResult.getMsg());
        }
        Long subCartId = cartResult.getData().longValue();

        // 3. 联查商品信息 (价格、状态)
        GoodsRealInfoDTO goodsInfo = shopCarAndGoodsDao.selectGoodsRealInfo(dto.getGoodsId(), dto.getModelId());

        // 4. 状态校验 (0为上架)
        if (goodsInfo == null || !"0".equals(goodsInfo.getGoodsShelfStatus())) {
            return Result.error("商品已下架或不存在");
        }
        if (dto.getModelId() != null && dto.getModelId() != 0 && !"0".equals(goodsInfo.getGoodsModelStatus())) {
            return Result.error("商品规格已停售");
        }

        String finalGoodsStatus = goodsInfo.getGoodsShelfStatus();
        String finalModelStatus = (dto.getModelId() == null || dto.getModelId() == 0) ? "0" : goodsInfo.getGoodsModelStatus();

        // 5. 查找现有商品项
        LambdaQueryWrapper<ShopCarAndGoods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ShopCarAndGoods::getShopcarId, subCartId)
                .eq(ShopCarAndGoods::getGoodsId, dto.getGoodsId())
                .eq(ShopCarAndGoods::getModelId, dto.getModelId());

        ShopCarAndGoods existingItem = shopCarAndGoodsDao.selectOne(wrapper);

        if (existingItem != null) {
            // 【逻辑修正】计算新数量
            int newQuantity = existingItem.getQuantity() + dto.getQuantity();

            if (newQuantity <= 0) {
                // 如果数量 <= 0，删除该商品项
                shopCarAndGoodsDao.deleteById(existingItem.getItemId());
            } else {
                // 否则更新数量和价格快照
                existingItem.setQuantity(newQuantity);
                existingItem.setPriceAtAddition(goodsInfo.getRealPrice());
                existingItem.setGoodsStatus(finalGoodsStatus);
                existingItem.setModelStatus(finalModelStatus);
                shopCarAndGoodsDao.updateById(existingItem);
            }
        } else {
            // 如果不存在且数量为负，则无需操作(或报错)，这里假设只处理添加正数的情况
            if (dto.getQuantity() < 0) {
                return Result.error("商品不存在，无法减少数量");
            }

            // 新增记录
            ShopCarAndGoods newItem = ShopCarAndGoods.builder().build();
            BeanUtils.copyProperties(dto, newItem);
            newItem.setShopcarId(subCartId);
            newItem.setGoodsTypeId(goodsInfo.getGoodsTypeId());
            newItem.setPriceAtAddition(goodsInfo.getRealPrice());
            newItem.setIscheck("1"); // 默认选中
            newItem.setGoodsStatus(finalGoodsStatus);
            newItem.setModelStatus(finalModelStatus);
            shopCarAndGoodsDao.insert(newItem);
        }

        // 6. 更新总价
        shopCarService.updateCartSummary(subCartId, true);

        return Result.success("操作成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> batchDeleteGoods(ShopCarBatchDTO batchDTO) {
        if (batchDTO.getItemIds() == null || batchDTO.getItemIds().isEmpty()) {
            return Result.error("请选择要删除的商品");
        }

        List<ShopCarAndGoods> items = shopCarAndGoodsDao.selectBatchIds(batchDTO.getItemIds());
        if (items.isEmpty()) {
            return Result.success("删除成功");
        }

        Set<Long> affectedCartIds = items.stream()
                .map(ShopCarAndGoods::getShopcarId)
                .collect(Collectors.toSet());

        shopCarAndGoodsDao.deleteBatchIds(batchDTO.getItemIds());

        for (Long shopcarId : affectedCartIds) {
            shopCarService.updateCartSummary(shopcarId, true);
        }

        return Result.success("删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> batchCheckGoods(ShopCarBatchDTO batchDTO) {
        if (batchDTO.getItemIds() == null || batchDTO.getItemIds().isEmpty()) {
            return Result.error("请选择商品");
        }
        if (batchDTO.getIscheck() == null) {
            return Result.error("选中状态不能为空");
        }

        List<ShopCarAndGoods> items = shopCarAndGoodsDao.selectBatchIds(batchDTO.getItemIds());
        if (items.isEmpty()) {
            return Result.error("未找到商品信息");
        }

        LambdaUpdateWrapper<ShopCarAndGoods> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.in(ShopCarAndGoods::getItemId, batchDTO.getItemIds())
                .set(ShopCarAndGoods::getIscheck, batchDTO.getIscheck());

        shopCarAndGoodsDao.update(null, updateWrapper);

        Set<Long> affectedCartIds = items.stream()
                .map(ShopCarAndGoods::getShopcarId)
                .collect(Collectors.toSet());

        for (Long shopcarId : affectedCartIds) {
            shopCarService.updateCartSummary(shopcarId, true);
        }

        return Result.success("状态更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> clearMerchantCart(Integer outUserId, Integer merchantId) {
        if (outUserId == null || merchantId == null) {
            return Result.error("参数错误");
        }

        // 1. 查找主购物车ID
        Long mainCartId = shopCarDao.selectMainCartId(outUserId);
        if (mainCartId == null) {
            return Result.success("购物车已清空"); // 没主购物车，自然也没子购物车
        }

        // 2. 查找子购物车ID
        Long subCartId = shopCarDao.selectSubCartId(mainCartId, merchantId);
        if (subCartId == null) {
            return Result.success("购物车已清空");
        }

        // 3. 删除该子购物车下所有商品
        LambdaQueryWrapper<ShopCarAndGoods> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(ShopCarAndGoods::getShopcarId, subCartId);
        shopCarAndGoodsDao.delete(deleteWrapper);

        // 4. 更新总价 (此时商品为空，总价变0，起送状态变未达标)
        shopCarService.updateCartSummary(subCartId, true);

        return Result.success("购物车清空成功");
    }
}