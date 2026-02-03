package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.GoodstypeDTO;
import com.shenkong.entity.Goodstype;
import com.shenkong.entity.Merchant;
import com.shenkong.service.GoodstypeService;
import com.shenkong.util.Result;
import com.shenkong.vo.GoodstypeSimpleVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/goodstype")
public class GoodstypeController {

    @Autowired
    private GoodstypeService goodstypeService;

    /**
     * 获取商品分类列表
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @return 商品分类列表
     */
    @RequestMapping("/goodstypeList")
    public Result<IPage<GoodstypeDTO>> getGoodstypeList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        IPage<GoodstypeDTO> goodstypePage = goodstypeService.getGoodstypeList(pageNum, pageSize);
        return Result.success(goodstypePage);
    }

    /**
     * 删除商品分类
     * @param goodsTypeId 商品分类ID
     * @return 删除结果
     */
    @RequestMapping("/deleteGoodstype")
    public Result<Integer> deleteGoodstype(@RequestParam Integer goodsTypeId) {
        return goodstypeService.deleteGoodstype(goodsTypeId);
    }

    /**
     * 添加商品分类
     * @param goodstype 商品分类
     * @return 添加结果
     */
    @RequestMapping("/addGoodstype")
    public Result<Integer> addGoodstype(@RequestBody Goodstype goodstype) {
        return goodstypeService.addGoodstype(goodstype);
    }

    /**
     * 修改商品分类
     * @param goodstype
     * @return 修改结果
     */
    @RequestMapping("/updateGoodstype")
    public Result<Integer> updateGoodstype(@RequestBody Goodstype goodstype) {
        return goodstypeService.updateGoodstype(goodstype);
    }

    /**
     * 获取顶级商品分类列表
     * @return 顶级商品分类列表
     */
    @RequestMapping("/getPreGoodstype")
    public Result<List<GoodstypeDTO>> getPreGoodstype() {
        return goodstypeService.getPreGoodstype();
    }





    /**
     * 商家端：获取可选分类名称列表
     * 前端调用示例：/goodstype/getMerchantGoodstypeNames?merchantId=1
     */
    @RequestMapping("/getMerchantGoodstypeNames")
    public Result<List<GoodstypeSimpleVO>> getMerchantGoodstypeNames(@RequestParam Integer merchantId) {
        if (merchantId == null) {
            return Result.error("商家ID不能为空");
        }
        return goodstypeService.getMerchantGoodstypeNames(merchantId);
    }

    /**
     * 商家端：添加私有子分类
     * 前端传 JSON：{ "goodsTypeName": "特色拉面", "merchantId": 1 }
     */
    @RequestMapping("/addMerchantPrivateType")
    public Result<Integer> addMerchantPrivateType(@RequestBody Goodstype goodstype) {
        // 从实体对象中获取 merchantId
        if (goodstype == null || goodstype.getMerchantId() == null) {
            return Result.error("分类内容或商家ID不能为空");
        }
        return goodstypeService.addMerchantPrivateType(goodstype, goodstype.getMerchantId());
    }

}
