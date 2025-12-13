package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderStatusDTO;
import com.shenkong.entity.Order;
import com.shenkong.util.Result;

import java.util.List;

public interface OrderService {
    //查询服务人员订单列表
    Result<IPage<Order>> getAllServiceStaffOrders(Integer pageNum, Integer pageSize);
    //根据条件查询服务人员列表
    Result<IPage<Order>> queryOrdersByFlexibleCondition(
            Integer pageNum,
            Integer pageSize,
            String orderInfo,
            String orderNum,
            String serviceStaffName,
            String orderStatus
    );
    //查询订单组对应的所有状态信息
    Result<List<OrderStatusDTO>> getOrderGroupStatusList();
    //根据orderId查询订单全部信息
    Result<Order> getOrderFullInfoById(Integer orderId);
    //删除服务人员订单
    Result<String> deleteOrderById(Integer orderId);
    // 修改订单状态
    //Result<String> updateOrderStatus(Integer orderId, String newOrderStatus);
    //查询全部商家订单
    Result<IPage<Order>> getMerchantOrders(Integer pageNum, Integer pageSize);

    // 商家订单多条件灵活查询
    Result<IPage<Order>> queryMerchantOrdersByFlexibleCondition(Integer pageNum, Integer pageSize,
                                                                String orderInfo, String orderNum,
                                                                String merchantName, String orderStatusName);
    // 根据orderId查询商家订单详情
    Result<Order> getMerchantOrderById(Integer orderId);
}
