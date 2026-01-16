package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.GoodsDao;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Merchant;
import com.shenkong.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;



/**
 * @Author 写你的名字
 * @Date 2026/1/15 下午5:23 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Slf4j
@RestController
@RequestMapping("/app/delivery")
public class DeliveryMerchantController {
    @Autowired
    private MerchantDao merchantDao;
    @Autowired
    private GoodsDao goodsDao;
    @GetMapping("/search_merchant")
    public Result searchMerchant(@RequestParam String key){
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getDelflag,"0")
                .like(Merchant::getMerchantName,key);
        Merchant merchant = merchantDao.selectOne(wrapper);
        return Result.success(merchant);

    }
    @GetMapping("/searchGoodsByApple")
    public Result searchGoodsByApple(){
        Integer goodsTypeId = 6;
        Result result = new Result();
        Map<String,Object> map = new HashMap<>();
        LambdaQueryWrapper<Goods> wrapper=  new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getGoodsTypeId,goodsTypeId)
                .eq(Goods::getDelflag,"0")
                .eq(Goods::getShelfStatus,"0");
        List<Goods> goods = goodsDao.selectList(wrapper);

        if (CollectionUtils.isEmpty(goods)) {
            result.setCode(200);
            result.setMsg("未查询到水果类商品");
            log.info("未查询到水果类商品，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        List<Integer> goodsIds = goods.stream().map(Goods::getGoodsId).collect(Collectors.toList());
        List<Integer> merchantIds = merchantDao.getMerchantIdByGoodsName(goodsIds);
        if (CollectionUtils.isEmpty(merchantIds)) {
            result.setCode(200);
            result.setMsg("未查询到关联商户");
            log.info("未查询到关联商户，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        map.put("goods",goods);
        List<Merchant> merchants = merchantDao.selectBatchIds(merchantIds);
        map.put("merchants",merchants);

        return Result.success(map);
    }
    @GetMapping("/searchGoodsByJuice")
    public Result searchGoodsByJuice(){
        Integer goodsTypeId = 3;
        Result result = new Result();
        Map<String,Object> map = new HashMap<>();
        LambdaQueryWrapper<Goods> wrapper=  new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getGoodsTypeId,goodsTypeId)
                .eq(Goods::getDelflag,"0")
                .eq(Goods::getShelfStatus,"0");
        List<Goods> goods = goodsDao.selectList(wrapper);

        if (CollectionUtils.isEmpty(goods)) {
            result.setCode(200);
            result.setMsg("未查询到饮品类商品");
            log.info("未查询到饮品类商品，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        List<Integer> goodsIds = goods.stream().map(Goods::getGoodsId).collect(Collectors.toList());
        List<Integer> merchantIds = merchantDao.getMerchantIdByGoodsName(goodsIds);
        if (CollectionUtils.isEmpty(merchantIds)) {
            result.setCode(200);
            result.setMsg("未查询到关联商户");
            log.info("未查询到关联商户，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        map.put("goods",goods);
        List<Merchant> merchants = merchantDao.selectBatchIds(merchantIds);
        map.put("merchants",merchants);

        return Result.success(map);
    }
    @GetMapping("/searchGoodsBySnack")
    public Result searchGoodsBySnack(){
        Integer goodsTypeId = 4;
        Result result = new Result();
        Map<String,Object> map = new HashMap<>();
        LambdaQueryWrapper<Goods> wrapper=  new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getGoodsTypeId,goodsTypeId)
                .eq(Goods::getDelflag,"0")
                .eq(Goods::getShelfStatus,"0");
        List<Goods> goods = goodsDao.selectList(wrapper);

        if (CollectionUtils.isEmpty(goods)) {
            result.setCode(200);
            result.setMsg("未查询到零食类商品");
            log.info("未查询到零食类商品，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        List<Integer> goodsIds = goods.stream().map(Goods::getGoodsId).collect(Collectors.toList());
        List<Integer> merchantIds = merchantDao.getMerchantIdByGoodsName(goodsIds);
        if (CollectionUtils.isEmpty(merchantIds)) {
            result.setCode(200);
            result.setMsg("未查询到关联商户");
            log.info("未查询到关联商户，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        map.put("goods",goods);
        List<Merchant> merchants = merchantDao.selectBatchIds(merchantIds);
        map.put("merchants",merchants);

        return Result.success(map);
    }
    @GetMapping("/searchGoodsByFood")
    public Result searchGoodsByFood(){
        Integer goodsTypeId = 26;
        Result result = new Result();
        Map<String,Object> map = new HashMap<>();
        LambdaQueryWrapper<Goods> wrapper=  new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getGoodsTypeId,goodsTypeId)
                .eq(Goods::getDelflag,"0")
                .eq(Goods::getShelfStatus,"0");
        List<Goods> goods = goodsDao.selectList(wrapper);

        if (CollectionUtils.isEmpty(goods)) {
            result.setCode(200);
            result.setMsg("未查询到美食类商品");
            log.info("未查询到美食类商品，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        List<Integer> goodsIds = goods.stream().map(Goods::getGoodsId).collect(Collectors.toList());
        List<Integer> merchantIds = merchantDao.getMerchantIdByGoodsName(goodsIds);
        if (CollectionUtils.isEmpty(merchantIds)) {
            result.setCode(200);
            result.setMsg("未查询到关联商户");
            log.info("未查询到关联商户，goodsTypeId：{}", goodsTypeId);
            result.setData(null);
            return result;
        }
        map.put("goods",goods);
        List<Merchant> merchants = merchantDao.selectBatchIds(merchantIds);
        map.put("merchants",merchants);

        return Result.success(map);
    }
}
