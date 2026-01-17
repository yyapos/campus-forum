package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.GoodsDao;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Merchant;
import com.shenkong.util.Result;
import com.shenkong.vo.ClassifyGoodsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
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
//    @Autowired
//    private GoodsDao goodsDao;
    private void fillDistanceAndTime(List<ClassifyGoodsVO> classifyGoodsVOS,Integer outUserId){
        for(ClassifyGoodsVO vo :classifyGoodsVOS){
//            Integer merchantId = vo.getMerchantId();
            vo.setDistants("0km");
            vo.setTimes("0min");
        }
    }
    private List<ClassifyGoodsVO> getMerchants(Integer goodsTypeId,Integer outUserId){
        List<ClassifyGoodsVO> classifyGoodsVOS = merchantDao.selectFoodGoodsBaseVO(goodsTypeId);
        if (CollectionUtils.isEmpty(classifyGoodsVOS)) {
            log.info("未查询到水果类商品或关联商户，goodsTypeId：{}", goodsTypeId);
            return List.of();
        }
        fillDistanceAndTime(classifyGoodsVOS, outUserId);
        return classifyGoodsVOS;
    }

    @GetMapping("/searchFruits_merchant")
    public Result searchMerchantFruits(@RequestParam(value = "key",required = false) String key){
        List<ClassifyGoodsVO> goodsVOList = getMerchants(6, null);
        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
            boolean contains = vo.getGoodsName().contains(key.trim());
            return contains;
        }).collect(Collectors.toList());

        return Result.success(searchResult);

    }
    @GetMapping("/searchJuice_merchant")
    public Result searchMerchantJuice(@RequestParam(value = "key",required = false) String key){
        List<ClassifyGoodsVO> goodsVOList = getMerchants(3, null);
        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
            boolean contains = vo.getGoodsName().contains(key.trim());
            return contains;
        }).collect(Collectors.toList());

        return Result.success(searchResult);

    }
    @GetMapping("/searchSnack_merchant")
    public Result searchMerchantSnack(@RequestParam(value = "key",required = false) String key){
        List<ClassifyGoodsVO> goodsVOList = getMerchants(4, null);
        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
            boolean contains = vo.getGoodsName().contains(key.trim());
            return contains;
        }).collect(Collectors.toList());

        return Result.success(searchResult);

    }
    @GetMapping("/searchFood_merchant")
    public Result searchMerchantFood(@RequestParam(value = "key",required = false) String key){
        List<ClassifyGoodsVO> goodsVOList = getMerchants(26, null);
        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
            boolean contains = vo.getGoodsName().contains(key.trim());
            return contains;
        }).collect(Collectors.toList());

        return Result.success(searchResult);

    }
    @GetMapping("/searchGoodsByFruits")
    public Result searchGoodsByFruits(@RequestParam Integer outUserId){
        Integer goodsTypeId = 6;
        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
        return Result.success(merchants);

    }

    @GetMapping("/searchGoodsByJuice")
    public Result searchGoodsByJuice(@RequestParam Integer outUserId){
        Integer goodsTypeId = 3;
        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
        return Result.success(merchants);

    }
    @GetMapping("/searchGoodsBySnack")
    public Result searchGoodsBySnack(@RequestParam Integer outUserId){
        Integer goodsTypeId = 4;
        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
        return Result.success(merchants);
    }
    @GetMapping("/searchGoodsByFood")
    public Result searchGoodsByFood(@RequestParam Integer outUserId){
        Integer goodsTypeId = 26;
        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
        return Result.success(merchants);
    }

}
