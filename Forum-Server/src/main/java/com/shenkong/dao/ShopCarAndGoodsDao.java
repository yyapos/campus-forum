package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.GoodsRealInfoDTO;
import com.shenkong.dto.OrderItemDTO;
import com.shenkong.entity.Order;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.entity.ShopCarAndGoods;
import com.shenkong.vo.ShopCarItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface ShopCarAndGoodsDao extends BaseMapper<ShopCarAndGoods> {

    /**
     * 声明方法：DAO 层直接联查商品和规格表的实时信息
     * 对应 ShopCarAndGoodsDao.xml 中的 selectGoodsRealInfo 语句
     * @param goodsId 商品ID
     * @param modelId 型号ID (用于区分规格)
     * @return 包含实时价格、状态等信息的 DTO
     */
    GoodsRealInfoDTO selectGoodsRealInfo(@Param("goodsId") Integer goodsId, @Param("modelId") Integer modelId);


    /**
     * 计算指定子购物车中所有选中商品项的总金额。
     * @param shopcarId 子购物车ID
     * @return 选中商品的总金额
     */
    BigDecimal sumTotalAmountByCartId(@Param("shopcarId") Long shopcarId);

    /**
     * 查询子购物车下的商品详情 (关联商品表、型号表)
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
     * 插入商家订单 (忽略服务人员信息)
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
                             @Param("contactTel") String contactTel, // 增加此参数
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
    // 获取配送费设置
    @Select("SELECT perKmFee, dayFee, nightFee FROM t_rider_rule LIMIT 1")
    Map<String, Object> selectRiderRule();
}
