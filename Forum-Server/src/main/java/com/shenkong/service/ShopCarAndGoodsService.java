package com.shenkong.service;

import com.shenkong.dto.ShopCarAddGoodsDTO;
import com.shenkong.dto.ShopCarBatchDTO;
import com.shenkong.util.Result;
import com.shenkong.vo.ShopCarItemVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 购物车与订单核心服务接口
 * 已适配多维度规格（基础价 + 多个规格累加价）逻辑
 */
public interface ShopCarAndGoodsService {

    /**
     * 添加/修改商品数量。
     * 如果数量增减后 <= 0，会自动删除该商品项。
     * 逻辑变更：现在支持传入 List<Integer> modelIds 并在后台累加价格
     */
    Result<String> addGoodsToCart(ShopCarAddGoodsDTO addGoodsDTO);

    /**
     * 批量删除购物车商品 (主购物车选中删除用这个)
     */
    Result<String> batchDeleteGoods(ShopCarBatchDTO batchDTO);

    /**
     * 批量更新选中状态 (结算前用这个)
     */
    Result<String> batchCheckGoods(ShopCarBatchDTO batchDTO);

    /**
     * 清空指定商家的购物车 (商家购物车一键清空)
     * @param outUserId 用户ID
     * @param merchantId 商家ID
     * @return 操作结果
     */
    Result<String> clearMerchantCart(Integer outUserId, Integer merchantId);

    /**
     * 第一阶段：初始化订单
     * 创建待支付订单（状态1），返回支付批次号(payBatchNum)及初始总运费。
     * 即使是单商家下单，也会生成唯一的支付批次号以统一支付接口。
     * 逻辑变更：内部将 modelIds 字符串还原为“分量、辣度”等文本展示
     */
    Result<Map<String, Object>> initOrder(Integer outUserId, Integer merchantId);

    /**
     * 第二阶段：计费预览
     * 仅供前端切换地址时回显金额，不持久化。
     */
    Result<BigDecimal> previewDeliveryFee(Integer outUserId, Integer merchantId, Integer addressId);

    /**
     * 第三阶段：确认提交订单 (信息固化)
     * 根据支付批次号锁定该批次下所有订单的地址、金额及备注。
     * 锁定后订单状态保持为待付款 (1)，随后前端调用支付模块请求支付。
     */
    Result<String> updateOrderInfo(Integer outUserId, String payBatchNum, Integer addressId, String remark);

    /**
     * 初始化主购物车订单（多商家合并下单）
     * 功能：遍历主购物车中选中的所有商家，为每个商家生成子订单，并绑定统一的支付批次号。
     * @param outUserId 用户ID
     * @return 包含 payBatchNum、总金额及子订单列表的结果集
     */
    Result<Map<String, Object>> initMainCartOrder(Integer outUserId);

    /**
     * 将规格ID字符串还原为展示文本（如 "10,20" -> "大杯、加冰"）
     * 供购物车列表及订单初始化阶段调用
     */
    List<ShopCarItemVO> handleItemModels(List<ShopCarItemVO> items);
}