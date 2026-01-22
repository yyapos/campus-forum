package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.GoodsDao;
import com.shenkong.dao.GoodstypeDao;
import com.shenkong.dao.MerchantDao;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Goodstype;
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

import java.util.*;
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
    private GoodstypeDao goodstypeDao;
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
        LambdaQueryWrapper<Goodstype> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Goodstype::getPreId,goodsTypeId)
                .eq(Goodstype::getDelflag,'0')
                .eq(Goodstype::getStatus,'0');
        List<Goodstype> childrentypes = goodstypeDao.selectList(queryWrapper);//所有子类分类对象
        log.debug("查询到分类{}的子类数量:{}",goodsTypeId,childrentypes.size());
        List<Integer> goodIds = new ArrayList<>();
        goodIds.add(goodsTypeId);
        if(!CollectionUtils.isEmpty(childrentypes)){
            List<Integer> childTypeIds = childrentypes.stream().map(Goodstype::getGoodsTypeId)
                    .collect(Collectors.toList());


             goodIds.addAll(childTypeIds);
        }
        //根据子类分类的每一个id  查询 商品表内 goodstypeId为该分类的 所有商品
        List<ClassifyGoodsVO> classifyGoodsVOS = merchantDao.selectFoodGoodsBaseVO(goodIds);
        if (CollectionUtils.isEmpty(classifyGoodsVOS)) {
            log.info("未查询到该类商品或关联商户，goodsTypeId：{}", goodsTypeId);
            return List.of();
        }
        fillDistanceAndTime(classifyGoodsVOS, outUserId);
        return classifyGoodsVOS;
    }
//获取搜索后的  商品
    @GetMapping("/searchTypeMerchant")
    public Result searchMerchantFruits(@RequestParam(value = "key",required = false) String key,@RequestParam(value = "goodsTypeId") Integer goodsTypeId){
        List<ClassifyGoodsVO> goodsVOList = getMerchants(goodsTypeId, null);
        if(key==null || key.trim().isEmpty()){
            log.debug("搜索关键词为空，返回所有商品");
           return Result.success(goodsVOList);
        }

        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
            boolean contains = vo.getGoodsName().contains(key.trim());
            return contains;
        }).collect(Collectors.toList());

        return Result.success(searchResult);

    }
    //获取分类后的商品
    @GetMapping("/searchGoods")
    public Result searchGoodsByFruits(@RequestParam Integer outUserId,@RequestParam Integer goodsTypeId){
        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
        return Result.success(merchants);

    }
        @GetMapping("/getAllParentType")
        //获取所有大类商品
    public Result searchGoodsTypeParent(){
        LambdaQueryWrapper<Goodstype> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goodstype::getMerchantId,0)
                .eq(Goodstype::getDelflag,"0")
                .eq(Goodstype::getStatus,"0")
                .eq(Goodstype::getPreId,0);
        List<Goodstype> goodstypes = goodstypeDao.selectList(wrapper);
        Map<Integer, String> StringMap = goodstypes.stream().collect(Collectors.toMap(
                Goodstype::getGoodsTypeId,
                Goodstype::getGoodsTypeName
        ));
        System.out.println("StringMap = " + StringMap);
        return Result.success(StringMap);
    }
//    @GetMapping("/searchJuice_merchant")
//    public Result searchMerchantJuice(@RequestParam(value = "key",required = false) String key){
//        List<ClassifyGoodsVO> goodsVOList = getMerchants(3, null);
//        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
//            boolean contains = vo.getGoodsName().contains(key.trim());
//            return contains;
//        }).collect(Collectors.toList());
//
//        return Result.success(searchResult);
//
//    }
//    @GetMapping("/searchSnack_merchant")
//    public Result searchMerchantSnack(@RequestParam(value = "key",required = false) String key){
//        List<ClassifyGoodsVO> goodsVOList = getMerchants(4, null);
//        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
//            boolean contains = vo.getGoodsName().contains(key.trim());
//            return contains;
//        }).collect(Collectors.toList());
//        return Result.success(searchResult);
//
//    }
//    @GetMapping("/searchFood_merchant")
//    public Result searchMerchantFood(@RequestParam(value = "key",required = false) String key){
//        List<ClassifyGoodsVO> goodsVOList = getMerchants(26, null);
//        List<ClassifyGoodsVO> searchResult = goodsVOList.stream().filter(vo -> {
//            boolean contains = vo.getGoodsName().contains(key.trim());
//            return contains;
//        }).collect(Collectors.toList());
//
//        return Result.success(searchResult);
//
//    }


//    @GetMapping("/searchGoodsByJuice")
//    public Result searchGoodsByJuice(@RequestParam Integer outUserId){
//        Integer goodsTypeId = 3;
//        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
//        return Result.success(merchants);
//
//    }
//    @GetMapping("/searchGoodsBySnack")
//    public Result searchGoodsBySnack(@RequestParam Integer outUserId){
//        Integer goodsTypeId = 4;
//        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
//        return Result.success(merchants);
//    }
//    @GetMapping("/searchGoodsByFood")
//    public Result searchGoodsByFood(@RequestParam Integer outUserId){
//        Integer goodsTypeId = 26;
//        List<ClassifyGoodsVO> merchants = getMerchants(goodsTypeId, outUserId);
//        return Result.success(merchants);
//    }

}
