package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.OrderStatusDTO;
import com.shenkong.dto.ServiceOrderDTO;
import com.shenkong.dto.TakeoutRiderDTO;
import com.shenkong.entity.Model;
import com.shenkong.entity.Order;
import com.shenkong.vo.*;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderDao extends BaseMapper<Order> {
    //查询服务人员订单列表
    IPage<Order> selectAllServiceStaffOrders(IPage<Order> page);
    //根据条件查询服务人员订单列表
    IPage<Order> selectOrdersByFlexibleCondition(
            Page<Order> page,
            @Param("orderInfo") String orderInfo,
            @Param("orderNum") String orderNum,
            @Param("serviceStaffName") String serviceStaffName,
            @Param("orderStatus") String orderStatus
    );
    //查询订单组对应的所有状态信息（返回dkey和dictionaryName）
    List<OrderStatusDTO> selectOrderGroupStatusList();
    //根据orderId查询订单全部信息
    Order selectOrderFullInfoById(@Param("orderId") Integer orderId);
    // 查询全部商家订单
    IPage<Order> selectMerchantOrders(IPage<Order> page);

    // 商家订单多条件灵活查询（支持订单信息/编号/商家名称/订单状态）
    IPage<Order> selectMerchantOrdersByFlexibleCondition(Page<Order> page,
                                                         @Param("orderInfo") String orderInfo,
                                                         @Param("orderNum") String orderNum,
                                                         @Param("merchantName") String merchantName,
                                                         @Param("orderStatus") String orderStatus);

    // 根据orderId查询商家订单详情
    Order selectMerchantOrderById(@Param("orderId") Integer orderId);





    /**
     * 根据校区ID查询待接单的服务订单列表
     * 注意：
     * 1. 不分页 (移动端列表)
     * 2. 需关联 t_outuser 筛选校区
     * 3. 需关联 t_order_details 获取详情
     */
    List<ServiceOrderDTO> selectWaitingOrdersBySchoolId(@Param("schoolId") Integer schoolId, @Param("outUserId") Integer outUserId);
    /**
     * 服务人员接单
     * 在 SQL 内部通过 staffId 查询 t_outuser 获取姓名并完成更新
     * @param orderId 订单ID
     * @param staffId 服务人员ID
     * @return 更新成功的行数
     */
    int acceptOrder(@Param("orderId") Integer orderId, @Param("staffId") Integer staffId);
    /**
     * 确认送达：修改状态并结算金额
     * @param orderId 订单ID
     * @param staffId 服务人员ID（用于安全校验）
     * @return 受影响行数
     */
    int completeOrderAndSettlement(@Param("orderId") Integer orderId, @Param("staffId") Integer staffId);
    /**
     * 根据服务人员ID及状态列表查询校园服务订单
     * @param staffId 服务人员ID
     * @param statusList 状态集合
     */
    List<ServiceOrderDTO> selectServiceOrdersByStaffId(@Param("staffId") Integer staffId,
                                                       @Param("statusList") List<String> statusList);




    // 用户端

    /**
     * 获取外卖状态字典映射 (preId=15)
     */
    List<OrderStatusDTO> selectTakeoutDictionary();

    /**
     * 查询外卖订单列表
     * 判定逻辑：serviceStaffId IS NULL
     */
    List<Order> selectTakeoutOrders(
            @Param("outUserId") Integer outUserId,
            @Param("statusList") List<String> statusList
    );

    /**
     * 查询外卖订单商品项及其图片、规格回显
     */
    List<TakeoutOrderItemVO> selectTakeoutOrderItems(@Param("orderId") Integer orderId);
    /**
     * 根据订单主键ID查询订单详情
     * @param orderId 订单ID
     * @return 订单实体对象
     */
    Order selectOrderById(@Param("orderId") Integer orderId);
    /**
     * 根据订单编号在骑手订单表中查询骑手姓名和电话
     * @param orderNum 订单编号
     * @return 包含骑手信息的 Map (字段包含 riderName, riderTel)
     */
    TakeoutRiderDTO selectRiderInfoByOrderNum(@Param("orderNum") String orderNum);

    // 获取配送费设置
    @Select("SELECT perKmFee, dayFee, nightFee FROM t_rider_rule LIMIT 1")
    Map<String, Object> selectRiderRule();




    // 商家端订单
    /**
     * 商家端：根据特定状态分页查询外卖订单
     * @param merchantId 商家ID
     * @param statusList 实际状态码 (如: 待出餐传'3')
     */
    List<MerchantTakeoutOrderVO> selectMerchantTakeoutOrders(
            @Param("merchantId") Integer merchantId,
            @Param("statusList") List<String> statusList
    );
    /**
     * 商家操作：出餐完成
     * @param orderId 订单ID
     * @param merchantId 商家ID（用于越权校验）
     * @return 受影响行数
     */
    int completeFoodPreparation(@Param("orderId") Integer orderId, @Param("merchantId") Integer merchantId);


    @Select("SELECT merchantProfit FROM t_order WHERE merchantId = #{merchantId} " +
            "AND orderTime LIKE CONCAT(#{today}, '%') " +  // 用CONCAT函数拼接通配符
            "AND orderStatus = '4'")
    List<String> getTodayEarnings(@Param("merchantId") Integer merchantId, @Param("today") String today);
    /**
     * 查询商家所有订单的收益
     * @param merchantId 商家ID
     * @return 所有订单的收益列表（字符串形式）
     */
    @Select("SELECT merchantProfit FROM t_order WHERE merchantId = #{merchantId} " +
            "AND orderStatus = '4'")
    List<String> getAllEarnings(Integer merchantId);

    /**
     * 获取商家进行中的外卖订单
     * @param merchantId 商家ID
     * @param statusList 状态列表
     * @return 进行中的外卖订单列表
     */
    List<MerchantTakeoutOrderVO> selectMerchantOngoingOrders(@Param("merchantId") Integer merchantId, @Param("statusList") List<String> statusList);



    // 合伙人端 统计我的商户订单信息
    /**
     * 根据合伙人ID统计其旗下所有商家的订单数据
     * @param partnerId 合伙人ID
     * @return 包含 totalOrders(累计) 和 todayOrders(今日) 的 Map
     */
    PartnerStatsVO selectPartnerMerchantOrderStats(@Param("partnerId") Integer partnerId);
    /**
     * 查询合伙人旗下所有商家的订单详情列表
     * @param partnerId 合伙人ID
     * @return PartnerOrderVO 列表
     */
    List<PartnerOrderVO> selectPartnerOrderList(@Param("partnerId") Integer partnerId);

    /**
     * 获取该合伙人关联的所有商家简要信息（ID和名称）
     * @param partnerId 合伙人ID
     * @return 商家列表 Map 包含 merchantId 和 merchantName
     */
    List<PartnerMerchantVO> selectMerchantListByPartnerId(@Param("partnerId") Integer partnerId);
    /**
     * 根据商家ID统计今日数据（使用t_order_item中的price计算）
     */
    MerchantDataVO selectMerchantTodayData(@Param("merchantId") Integer merchantId);


    List<Model> selectModelNamesByIds(@Param("ids") List<Integer> ids);
}
