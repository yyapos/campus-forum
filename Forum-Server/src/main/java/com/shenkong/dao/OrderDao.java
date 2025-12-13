package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.OrderStatusDTO;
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
}
