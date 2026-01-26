package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderCreateByDetailsIdDTO;
import com.shenkong.dto.OrderCreateDTO;
import com.shenkong.dto.OrderDetailsCreateDTO;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import org.apache.ibatis.annotations.Param;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

public interface OrderUserService {
    /**
     * 查询用户默认地址
     */
    Result<Object> getDefaultAddressByOutUserId(Integer outUserId);

    /**
     * 分页查询用户地址
     */
    Result<IPage<OrderUserDTO>> getAddressByOutUserIdWithPage(Integer outUserId, Integer pageNum, Integer pageSize);

    /**
     * 处理发货信息
     */
    Result<OrderUserDTO> handleDeliveryInfo(Map<String, Object> paramMap);
    /**
     * 编辑地址接口
     */
    Result<IPage<OrderUserDTO>> editAddress(Map<String, Object> paramMap);
    /**
     * 逻辑删除地址
     */
    Result<Object> deleteAddress(@RequestBody Map<String, Object> paramMap);
    /**
     * 创建订单详情
     */
    Result<OrderDetailsCreateVO> createOrderDetails(OrderDetailsCreateDTO dto);

    /**
     * 根据订单详情ID创建订单
     */
    Result<OrderCreateVO> createOrderByDetailsId(OrderCreateByDetailsIdDTO dto);
    /**
     * 分页查询用户的全部服务人员订单（分组返回帮我送/帮我取）
     */
    Result<Map<String, Object>> getStaffOrderByOutUserId(Map<String, Object> paramMap);
    /**
     * 根据orderId查询订单详情
     */
    Result<OrderDetailVO> getOrderDetailByOrderId(Integer orderId);
    /**
     * 查询待支付的订单
     */
    Result<Map<String, Object>> getOrderListByOutUserIdAndStatus1(Map<String, Object> paramMap);
    /**
     * 查询待收货的订单
     */
    Result<Map<String, Object>> getOrderListByOutUserIdAndStatus2(Map<String, Object> paramMap);
    /**
     * 查询已完成的订单
     */
    Result<Map<String, Object>> getOrderListByOutUserIdAndStatus4(Map<String, Object> paramMap);
    //手动更新订单状态（待付款→待派送）
    Result<OrderDetailVO> updateOrderStatusToPaid(Integer outUserId, Integer orderId);
    //根据serviceId查询是否允许线下交易
    Result<Object> checkOfflineTransactionByServiceId(Integer serviceId);
    //线下支付
    Result<Object> offlinePay(Integer orderId);
    //删除待接单订单
    Result<Object> deleteOrder(Integer orderId);
    //分页查询服务名称列表
    Result<IPage<ServiceNameVO>> getServiceNameWithPage(Integer pageNum, Integer pageSize);
}