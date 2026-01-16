package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Model;
import com.shenkong.entity.ModelType;
import com.shenkong.service.GoodsService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/4  9:37
 * @Version: 1.0
 */
@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;
    @PostMapping("/addGoods")
    public Result<Integer> addGoods(Goods goods) {
        try {
            return goodsService.addGoods(goods);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (IOException e) {
            return Result.error("图片上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("商品添加失败：" + e.getMessage());
        }
    }

    @RequestMapping("/updateGoods")
    public Result<Integer> updateGoods(@RequestBody Goods goods) {
        try {
            return goodsService.updateGoods(goods);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("商品更新失败：" + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result<IPage<Goods>> getGoodsList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String goodsName,
            @RequestParam(required = false) String shelfStatus,
            @RequestParam(required = false) String status
    ) {
        try {
            return goodsService.getGoodsList(pageNum, pageSize, goodsName,shelfStatus,status);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询商品列表失败：" + e.getMessage());
        }
    }

    @RequestMapping("/deleteGoods")
    public Result<Integer> deleteGoods(@RequestParam Integer goodsId){
        return this.goodsService.deleteGoods(goodsId);
    }

    @RequestMapping("/changeGoodsShelfStatus")
    public Result<Integer> changeGoodsShelfStatus(@RequestParam Integer goodsId,@RequestParam String shelfStatus){
        return this.goodsService.changeGoodsShelfStatus(goodsId,shelfStatus);
    }

    @RequestMapping("/insertModel")
    public Result<Integer> insertModel(@RequestBody Model model){
        return this.goodsService.insertModel(model);
    }

    @RequestMapping("/getAlltModel")
    public Result<List<Model>> getAlltModel(){
        return this.goodsService.getAlltModel();
    }

    @RequestMapping("/updateModel")
    public Result<Integer> updateModel(@RequestBody Model model){
        return this.goodsService.updateModel(model);
    }

    @RequestMapping("/insertModelType")
    public Result<Integer> insertModelType(@RequestBody ModelType modeltype){
        return this.goodsService.insertModelType(modeltype);
    }


    @RequestMapping("/showGoods")
    public Result<Goods> showGoods(Integer id){
        Goods goods = this.goodsService.showGoods(id);

        return Result.success(goods);
    }





    /**
     * 通过商品类型id查询该类型下的商品列表
     * @param id 商品类型id
     * @return 商品列表
     */
    @RequestMapping("/getGoodsListByTypeId")
    public Result<List<Goods>> getGoodsListByTypeId(@RequestParam Integer id){
        return this.goodsService.getGoodsListByTypeId(id);
    }

    /**
     * 通过商户id查询商品列表
     * @param merchantId 商户id
     * @return 商品列表
     */
    @RequestMapping("/getGoodsListByMerchantId")
    public Result<List<Goods>> getGoodsListByMerchantId(@RequestParam Integer merchantId){
        return this.goodsService.getGoodsListByMerchantId(merchantId);
    }
}
