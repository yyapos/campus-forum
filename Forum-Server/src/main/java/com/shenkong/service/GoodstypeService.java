package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.GoodstypeDTO;
import com.shenkong.entity.Goodstype;
import com.shenkong.util.Result;
import com.shenkong.vo.GoodstypeSimpleVO;

import java.util.List;

public interface GoodstypeService {
    /**
     * 获取商品分类列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 商品分类列表
     */
    IPage<GoodstypeDTO> getGoodstypeList(Integer pageNum, Integer pageSize);

    /**
     * 删除商品分类
     * @param goodstypeId 商品分类DTO
     * @return 删除结果
     */
    Result<Integer> deleteGoodstype(Integer goodstypeId);

    /**
     * 添加商品分类
     * @param goodstype 商品分类DTO
     * @return 添加结果
     */
    Result<Integer> addGoodstype(Goodstype goodstype);

    /**
     * 修改商品分类
     * @param goodstype
     * @return 修改结果
     */
    Result<Integer> updateGoodstype(Goodstype goodstype);

    /**
     * 获取所有顶级分类
     * @return 顶级分类列表
     */
    Result<List<GoodstypeDTO> > getPreGoodstype();



    // 商家端
    /**
     * 商家端：获取可选分类名称列表（过滤掉商家自身主分类）
     */
    Result<List<GoodstypeSimpleVO>> getMerchantGoodstypeNames(Integer currentMerchantId);

    /**
     * 商家端：添加私有子分类
     * 逻辑：自动查找/创建以商家名命名的顶级分类，并作为其父级挂载
     * @param goodstype 待添加的子分类信息
     * @param currentMerchantId 当前登录商家ID
     * @return 操作结果
     */
    Result<Integer> addMerchantPrivateType(Goodstype goodstype, Integer currentMerchantId);
}
