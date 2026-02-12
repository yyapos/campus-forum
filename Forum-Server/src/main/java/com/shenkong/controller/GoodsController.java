package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Goodstype;
import com.shenkong.entity.Model;
import com.shenkong.entity.ModelType;
import com.shenkong.service.GoodsImageService;
import com.shenkong.service.GoodsService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.Result;
import com.shenkong.util.UploadFileUtil2;
import com.shenkong.vo.GoodsInfoVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/goods")
public class GoodsController {

    @Autowired
    private GoodsService goodsService;

    // 辅助：获取配置的子目录（避免硬编码）
    @Value("${file.upload.sub-dir}")
    private String subDir;
    @Autowired
    private GoodsImageService goodsImageService;

    @Autowired
    private UploadFileUtil2 uploadFileUtil2;
    @Autowired
    private FileUploadUtil fileUploadUtil; // 复用原有工具类

    // ======================== 新增：商品图片上传（复用uploadAvatar） ========================
    /**
     * 上传商品主图（单张，和帖子图片上传逻辑一致）
     */
    @PostMapping("/upload/main")
    public Result<String> uploadMainImage(@RequestParam("file") MultipartFile file) {
        try {
            String imageUrl = fileUploadUtil.uploadAvatar(file); // 复用头像上传方法
            return Result.success(imageUrl);
        } catch (IOException | IllegalArgumentException e) {
            return Result.error("主图上传失败：" + e.getMessage());
        }
    }

    /**
     * 上传商品详情图（多张，和帖子多图上传逻辑一致）
     */
    @PostMapping("/upload/detail")
    public Result<List<String>> uploadDetailImages(@RequestParam("files") MultipartFile[] files) {
        try {
            List<String> urls = new ArrayList<>();
            for (MultipartFile file : files) {
                if (!file.isEmpty()) {
                    urls.add(fileUploadUtil.uploadAvatar(file)); // 复用头像上传方法
                }
            }
            return Result.success(urls);
        } catch (IOException | IllegalArgumentException e) {
            return Result.error("详情图上传失败：" + e.getMessage());
        }
    }

    // ======================== 修改：添加商品（关联图片） ========================
    @PostMapping("/addGoods")
    public Result<Integer> addGoods(
            @RequestBody Goods goods) {
        try {
            String mainImageUrl = goods.getMainImageUrl();
            List<String> detailImageUrls = goods.getDetailImageUrls();
            // 1. 添加商品基础信息
            Result<Integer> goodsResult = goodsService.addGoods(goods);
            if (goodsResult.getCode() != 200) {
                return goodsResult;
            }
            Integer goodsId = goods.getGoodsId(); // 新增后获取商品ID
            // 2. 保存主图
            if (mainImageUrl != null) {
                goodsImageService.saveGoodsImages(goodsId, List.of(mainImageUrl), "main");
            }
            // 3. 保存详情图
            if (detailImageUrls != null && !detailImageUrls.isEmpty()) {
                goodsImageService.saveGoodsImages(goodsId, detailImageUrls, "detail");
            }
            return Result.success(1);
        } catch (Exception e) {
            return Result.error("添加失败：" + e.getMessage());
        }
    }

    // ======================== 修改：更新商品（关联图片） ========================
    @PostMapping("/updateGoods")
    public Result<Integer> updateGoods(
            @RequestBody Goods goods
    ) {
        try {
            String mainImageUrl = goods.getMainImageUrl();
            List<String> detailImageUrls = goods.getDetailImageUrls();
            // 1. 更新商品基础信息
            Result<Integer> goodsResult = goodsService.updateGoods(goods);
            if (goodsResult.getCode() != 200) {
                return goodsResult;
            }
            Integer goodsId = goods.getGoodsId();
            // 2. 更新主图（传了新路径才更）
            if (mainImageUrl != null) {
                goodsImageService.saveGoodsImages(goodsId, List.of(mainImageUrl), "main");
            }
            // 3. 更新详情图（传了新路径才更）
            if (detailImageUrls != null && !detailImageUrls.isEmpty()) {
                goodsImageService.saveGoodsImages(goodsId, detailImageUrls, "detail");
            }
            return Result.success(1);
        } catch (Exception e) {
            return Result.error("更新失败：" + e.getMessage());
        }
    }

    // ======================== 修改：查询商品（组装图片信息） ========================
    @GetMapping("/showGoods")
    public Result<Goods> showGoods(@RequestParam Integer id) {
        Goods goods = goodsService.showGoods(id);
        // 组装图片信息
        goods.setMainImage(goodsImageService.getMainImage(id));
        goods.setDetailImages(goodsImageService.getDetailImages(id));
        return Result.success(goods);
    }

    // ======================== 原有接口（保留不变） ========================
    @GetMapping("/list")
    public Result<IPage<Goods>> getGoodsList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String goodsName,
            @RequestParam(required = false) String shelfStatus,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer merchantId
    ) {
        try {
            Result<IPage<Goods>> result = goodsService.getGoodsList(pageNum, pageSize, goodsName, shelfStatus, status,merchantId);
            if (result == null || result.getData() == null) {
                // 返回空的分页对象，避免前端处理null
                Page<Goods> emptyPage = new Page<>(pageNum, pageSize);
                emptyPage.setRecords(Collections.emptyList());
                return Result.success(emptyPage);
            }
            // 为列表中每个商品组装主图
            if (result.getData().getRecords() != null) {
                result.getData().getRecords().forEach(goods -> {
                    goods.setMainImage(goodsImageService.getMainImage(goods.getGoodsId()));
                });
            }
            return result;
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }

    // 其他原有接口（deleteGoods/changeGoodsShelfStatus/insertModel等）保留不变...
    @RequestMapping("/deleteGoods")
    public Result<Integer> deleteGoods(@RequestParam Integer goodsId){
        return this.goodsService.deleteGoods(goodsId);
    }

    @RequestMapping("/changeGoodsShelfStatus")
    public Result<Integer> changeGoodsShelfStatus(@RequestParam Integer goodsId,@RequestParam String shelfStatus){
        return this.goodsService.changeGoodsShelfStatus(goodsId,shelfStatus);
    }


    // 1. 上传模型图片接口（前端先调这个）
    @PostMapping("/uploadModelImg")
    public Result<String> uploadModelImg(@RequestParam("file") MultipartFile file) {
        try {
            // 调用工具类上传，指定模型图片目录
            String imgUrl = uploadFileUtil2.uploadFile(file, subDir + "/modelImg");
            return Result.success(imgUrl); // 返回图片访问路径
        } catch (Exception e) {
            return Result.error("图片上传失败：" + e.getMessage());
        }
    }
    // 2. 新增模型接口（原有逻辑优化）
    @PostMapping("/insertModel")
    public Result<Integer> insertModel(@RequestBody Model model) {
        try {
            model.setModelId(null); // 清空主键避免冲突
            return goodsService.insertModel(model);
        } catch (Exception e) {
            return Result.error( "新增模型失败：" + e.getMessage());
        }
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
    public Result<Integer> insertModelType(@RequestBody ModelType modeltype) {
        return this.goodsService.insertModelType(modeltype);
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
     * 通过商户id查询商品列表（包含完整详细信息）
     * 该接口会返回：分类名称、主图、详情图集合、规格名称及对应价格
     * 过滤规则：仅显示审核通过(status=2)、未删除(delflag=0)且已上架的商品
     * * @param merchantId 商户id
     * @return 包含 GoodsInfoVo 列表的统一结果封装
     */
    @GetMapping("/getGoodsListByMerchantId")
    public Result<List<GoodsInfoVo>> getGoodsListByMerchantId(@RequestParam Integer merchantId) {
        // 1. 基础参数校验（也可以在 Service 层处理，这里做前置保护）
        if (merchantId == null) {
            return Result.error("请求参数错误：商户ID不能为空");
        }
        // 2. 调用 service 层，执行多表联查逻辑
        return this.goodsService.getGoodsListByMerchantId(merchantId);
    }


    @RequestMapping("/getGoodsTypes")
    public Result<List<Goodstype>> getGoodsTypes(@RequestParam Integer merchantId) {
        return this.goodsService.getGoodsTypes(merchantId);
    }
}