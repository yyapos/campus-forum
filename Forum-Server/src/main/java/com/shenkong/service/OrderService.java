package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderStatusDTO;
import com.shenkong.dto.ServiceOrderDTO;
import com.shenkong.entity.Order;
import com.shenkong.util.Result;
import com.shenkong.vo.MerchantTakeoutOrderVO;
import com.shenkong.vo.MerchantTodayVO;
import com.shenkong.vo.TakeoutOrderDetailVO;
import com.shenkong.vo.TakeoutOrderListVO;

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







    /**
     * 获取服务大厅待接单列表
     * @param currentSchoolId 当前服务人员选中的校区ID
     * @return 封装好的列表数据
     */
    Result<List<ServiceOrderDTO>> getWaitingServiceOrders(Integer currentSchoolId);
    /**
     * 执行接单业务
     * @param orderId 订单ID
     * @param staffId 服务人员的用户ID
     * @return 统一结果封装
     */
    Result<String> acceptOrder(Integer orderId, Integer staffId);
    /**
     * 服务人员确认送达订单
     * 逻辑：状态由 2(待收货) 变为 4(已完成)，并自动结算收益
     * @param orderId 订单ID
     * @param staffId 当前操作的服务人员ID
     * @return 业务处理结果
     */
    Result<String> finishOrder(Integer orderId, Integer staffId);
    /**
     * 获取服务人员自己的订单列表（服务中、已完成）
     * @param staffId 当前登录的服务人员ID
     * @param type 2:服务中, 3:已完成
     */
    Result<List<ServiceOrderDTO>> getServiceStaffMyOrders(Integer staffId, Integer type);


    /**
     * 获取外卖订单列表
     * @param outUserId 用户ID
     * @param type 0:全部, 1:待付款, 2:待收货, 3:已完成
     */
    Result<List<TakeoutOrderListVO>> getTakeoutOrderList(Integer outUserId, Integer type);

    /**
     * 获取外卖订单详情
     * @param orderId 订单ID
     */
    Result<TakeoutOrderDetailVO> getTakeoutOrderDetail(Integer orderId);




    /**
     * 获取商家端外卖订单列表
     * @param merchantId 商家ID
     * @param type 1:待出餐, 2:待取货, 3:配送中, 4:已完成
     */
    Result<List<MerchantTakeoutOrderVO>> getMerchantTakeoutOrderList(Integer merchantId, Integer type);
    /**
     * 商家端：出餐完成操作
     * @param orderId 订单ID
     * @param merchantId 商家ID（用于安全校验，确保商家只能操作自己的订单）
     */
    Result<String> finishPreparation(Integer orderId, Integer merchantId);
    /**
     * 统计商家今日经营数据（订单量与收益）
     * @param merchantId 商家ID
     * @return 统计结果
     */
    Result<MerchantTodayVO> getMerchantTodayStats(Integer merchantId);

    Result<Double> getTodayEarnings(Integer merchantId);
     Result<Double> getAllEarnings(Integer merchantId);
}
