package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.OrderStatusDTO;
import com.shenkong.dto.ServiceOrderDTO;
import com.shenkong.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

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
    List<ServiceOrderDTO> selectWaitingOrdersBySchoolId(@Param("schoolId") Integer schoolId);
    /**
     * 服务人员接单（高性能原子操作）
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
}
