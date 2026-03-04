package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.GoodsRealInfoDTO;
import com.shenkong.dto.OrderItemDTO;
import com.shenkong.dto.RiderRuleDTO;
import com.shenkong.entity.Model;
import com.shenkong.entity.Order;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.entity.ShopCarAndGoods;
import com.shenkong.vo.ShopCarItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ShopCarAndGoodsDao extends BaseMapper<ShopCarAndGoods> {

    /**
     * 声明方法：DAO 层直接联查商品和规格表的实时信息
     * 修改点：参数由 modelId 修改为 List<Integer> modelIds 以支持多维度规格价格累加
     * 对应 ShopCarAndGoodsDao.xml 中的 selectGoodsRealInfo 语句
     * @param goodsId 商品ID
     * @param modelIds 规格ID列表
     * @return 包含实时单价（基础价+规格累加价）、状态等信息的 DTO
     */
    GoodsRealInfoDTO selectGoodsRealInfo(@Param("goodsId") Integer goodsId, @Param("modelIds") List<Integer> modelIds);

    /**
     * 计算指定子购物车中所有选中商品项的总金额。
     * @param shopcarId 子购物车ID
     * @return 选中商品的总金额
     */
    BigDecimal sumTotalAmountByCartId(@Param("shopcarId") Long shopcarId);

    /**
     * 查询子购物车下的商品详情 (关联商品表、类型表)
     * 修改点：由于存储变为 modelIds 字符串，XML 内部已去掉直接联查 t_model
     */
    List<ShopCarItemVO> selectDetailedItemsByCartId(@Param("shopcarId") Long shopcarId);

    /**
     * 根据商家名称查询费率
     */
    BigDecimal selectMerchantRateByName(@Param("merchantName") String merchantName);

    /**
     * 查询合伙人全局费率
     */
    BigDecimal selectPartnerRate();

    /**
     * 根据商家名称查询商家的分佣比例
     * @param merchantName 商家名称
     * @return 商家分佣比例
     */
    BigDecimal selectMerchantCommissionRateByName(@Param("merchantName") String merchantName);

    /**
     * 插入商家订单 (包含支付批次号字段 payBatchNum)
     */
    int insertMerchantOrder(@Param("order") Order order);

    /**
     * 批量插入订单明细
     */
    int batchInsertOrderItems(@Param("list") List<OrderItemDTO> list);

    /**
     * 动态查询地址信息
     * 用于 initOrder 时查默认地址，或 updateOrderInfo 时查用户选中的地址
     * @param outUserId 用户ID
     * @param addressId 地址表主键 (若为null，则匹配 defaultFlag='1' 的记录)
     * @return 匹配的地址实体类
     */
    OrderUserAddress selectOrderAddress(@Param("outUserId") Integer outUserId, @Param("addressId") Integer addressId);

    /**
     * 支付确认后更新订单最终信息
     * 将地址、买家姓名、备注固化到订单表，并更新订单状态
     * @param orderId 订单ID (主键)
     * @param address 拼接后的完整收货地址快照 (对应表 address 字段)
     * @param outUserName 地址中的联系人姓名 (对应表 outUserName 字段)
     * @param remark 用户填写的订单备注 (对应表 serviceName 字段)
     * @param status 目标订单状态 (例如 "2" 代表待收货)
     * @return 影响行数
     */
    int updateOrderFinalInfo(@Param("orderId") Integer orderId,
                             @Param("address") String address,
                             @Param("outUserName") String outUserName,
                             @Param("contactTel") String contactTel,
                             @Param("remark") String remark,
                             @Param("status") String status,
                             @Param("newAmount") BigDecimal newAmount);

    /**
     * 支付超时自动取消订单
     * 只有当订单处于 '1'(待付款) 状态且未被删除时，才将其标记为逻辑删除 '1'
     * @param orderId 订单ID
     * @return 影响行数
     */
    int cancelOrderIfUnpaid(@Param("orderId") Integer orderId);

    /**
     * 根据主键 ID 查询订单详情
     */
    Order selectOrderById(@Param("orderId") Integer orderId);

    /**
     * 获取配送费设置规则
     */
    RiderRuleDTO selectRiderRule();

    /**
     * 根据外部用户ID查询其对应的微信openid
     * @param outUserId 外部用户ID
     * @return 用户的openid
     */
    String selectOpenidByOutUserId(@Param("outUserId") Integer outUserId);

    /**
     * 微信支付成功后的订单状态更新
     * 采用幂等设计：必须匹配订单号、金额且原状态为待支付，才允许更新
     * @param orderNum 订单编号 (对应微信的 out_trade_no)
     * @param payAmount 微信实付金额 (校验用)
     * @param targetStatus 目标状态 (如 "3" 代表待配送)
     * @return 影响行数
     */
    int updateOrderStatusAfterPay(@Param("orderNum") String orderNum,
                                  @Param("payAmount") BigDecimal payAmount,
                                  @Param("targetStatus") String targetStatus);

    /**
     * 查询商家地址
     * @param merchantId 商家ID
     * @return 商家地址
     */
    String selectMerchantAddressById(@Param("merchantId") Integer merchantId);

    /**
     * 根据订单号查询订单
     * @param orderNum 订单号
     * @return 订单实体
     */
    Order selectOrderByOrderNum(@Param("orderNum") String orderNum);

    /**
     * 根据支付批次号查询该批次下的所有订单记录
     * 用于合并支付时计算总金额及校验状态
     * @param payBatchNum 支付批次号 (对应微信支付的 out_trade_no)
     * @return 订单列表
     */
    List<Order> selectOrdersByBatchNum(@Param("payBatchNum") String payBatchNum);

    /**
     * 根据支付批次号批量更新订单状态 (用于合并支付回调)
     * @param payBatchNum 支付批次号
     * @param payAmount 微信支付通知的总金额（用于校验数据库金额是否一致）
     * @param targetStatus 目标状态 (外卖传 "3", 服务传 "4")
     */
    int updateStatusByBatchNum(@Param("payBatchNum") String payBatchNum,
                               @Param("payAmount") BigDecimal payAmount,
                               @Param("targetStatus") String targetStatus);

    /**
     * 累加服务人员收益到其余额账户 (t_outuser 表)
     * @param staffId 服务人员的用户ID
     * @param profit 需要累加的收益金额
     */
    int addStaffBalance(@Param("staffId") Integer staffId, @Param("profit") BigDecimal profit);


    /**
     * 批量查询规格名称和价格
     * 用于 handleItemModels 方法中将 modelIds 字符串还原为文本展示
     * @param ids 规格ID列表
     * @return 规格实体列表
     */
    List<Model> selectModelNamesByIds(@Param("ids") List<Integer> ids);
}