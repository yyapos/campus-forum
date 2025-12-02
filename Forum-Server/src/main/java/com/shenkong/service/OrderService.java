package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Order;
import com.shenkong.util.Result;
import com.shenkong.vo.OrderVO;

import java.util.List;

public interface OrderService {
    //查询服务人员订单列表
    Result<IPage<OrderVO>> getAllServiceStaffOrders(Integer pageNum, Integer pageSize);
    //根据条件查询服务人员列表
    Result<IPage<OrderVO>> queryServiceStaffOrdersByCondition(Integer pageNum, Integer pageSize,
                                                              String orderInformation, String orderNum,
                                                              String serviceStaffName, String orderStatus);
    //查询订单组对应的所有状态信息
    Result<List<Order>> getOrderGroupStatusList();
    //根据orderId查询订单全部信息
    Result<Order> getOrderFullInfoByOrderId(Integer orderId);
    //删除服务人员订单
    Result<String> deleteOrderById(Integer orderId);
}
