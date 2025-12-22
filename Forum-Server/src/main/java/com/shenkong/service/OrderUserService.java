package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderCreateDTO;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.util.Result;
import com.shenkong.vo.OrderCreateVO;
import com.shenkong.vo.OrderDetailVO;
import com.shenkong.vo.PayOrderResultVO;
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
     * @param paramMap 请求参数：outUserAddressId（必填）、contactAddress/doorNumber/contactName/contactTel（可选）、isSave（必填）、pageNum/pageSize（分页）
     * @return 该用户的地址分页列表
     */
    Result<IPage<OrderUserDTO>> editAddress(Map<String, Object> paramMap);
    /**
     * 逻辑删除地址
     * @param paramMap 请求参数：outUserAddressId（必填）
     * @return 删除结果
     */
    Result<Object> deleteAddress(@RequestBody Map<String, Object> paramMap);
    /**
     * 创建订单（同时插入t_order和t_order_details）
     */
    Result<OrderCreateVO> createOrder(OrderCreateDTO dto);
    /**
     * 分页查询用户的全部服务人员订单（分组返回帮我送/帮我取）
     */
    Result<Map<String, Object>> getStaffOrderByOutUserId(Map<String, Object> paramMap);
    /**
     * 根据orderId查询订单详情
     */
    Result<OrderDetailVO> getOrderDetailByOrderId(Integer orderId);
    /**
     * 支付订单
     */
    // 获取支付参数（返回Result<PayOrderResultVO>，完全匹配Result类）
    Result<Map<String, String>> getPayParams(Map<String, Object> paramMap);

    // 微信回调（返回字符串，微信要求的响应格式）
    String handleWechatPayNotify(String notifyData);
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
}