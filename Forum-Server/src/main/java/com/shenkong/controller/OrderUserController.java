package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderCreateDTO;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.service.OrderUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.OrderCreateVO;
import com.shenkong.vo.OrderDetailVO;
import com.shenkong.vo.OrderStaffPageVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/contact")
public class OrderUserController {

    @Autowired
    private OrderUserService orderUserService;

    /**
     * 根据outUserId查询用户姓名、脱敏手机号、默认地址
     */
    @RequestMapping("/defaultContact")
    public Object getDefaultAddress(@RequestBody Map<String, Integer> paramMap) {
        Integer outUserId = paramMap.get("outUserId");
        return orderUserService.getDefaultAddressByOutUserId(outUserId);
    }
    /**
     * 查询用户地址信息
     */
    @RequestMapping("/outUserAddress")
    public Result<IPage<OrderUserDTO>> getAddressByOutUserIdWithPage(@RequestBody Map<String, Integer> paramMap) {
        Integer outUserId = paramMap.get("outUserId");
        Integer pageNum = paramMap.get("pageNum");
        Integer pageSize = paramMap.get("pageSize");
        return orderUserService.getAddressByOutUserIdWithPage(outUserId, pageNum, pageSize);
    }
    /**
     * 处理发货信息接口
     * 请求方式：POST
     * 请求地址：/order-user/delivery-info
     * 请求体：{"outUserId":1,"contactName":"张三","contactTel":"18812345678","contactAddress":"某某社区1号楼-1-101","isSave":1}
     */
    @RequestMapping("/deliveryInfo")
    public Result<OrderUserDTO> handleDeliveryInfo(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.handleDeliveryInfo(paramMap);
    }
    /**
     * 编辑地址接口
     */
    @RequestMapping("/updateAddress")
    public Result<IPage<OrderUserDTO>> editAddress(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.editAddress(paramMap);
    }
    /**
     * 删除地址接口
     */
    @RequestMapping("/deleteAddress")
    public Result<Object> deleteAddress(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.deleteAddress(paramMap);
    }
    /**
     * 创建订单接口
     * 请求地址：/orderUser/createOrder
     */
    @RequestMapping("/createOrder")
    public Result<OrderCreateVO> createOrder(@RequestBody OrderCreateDTO dto) {
        return orderUserService.createOrder(dto);
    }
    /**
     * 查询用户的订单
     * 请求地址：/orderUser/getStaffOrder
     */
    @RequestMapping("/getStaffOrder")
    public Result<Map<String, Object>> getStaffOrder(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.getStaffOrderByOutUserId(paramMap);
    }
    /**
     * 根据orderId查询订单详情
     * 请求地址：/orderUser/getOrderDetail
     * 请求体：{"orderId": 155}
     */
    @RequestMapping("/getOrderDetail")
    public Result<OrderDetailVO> getOrderDetail(@RequestBody Map<String, Object> paramMap) {
        // 解析orderId参数
        Integer orderId = null;
        if (paramMap.get("orderId") != null) {
            orderId = paramMap.get("orderId") instanceof Integer
                    ? (Integer) paramMap.get("orderId")
                    : Integer.parseInt(paramMap.get("orderId").toString());
        }
        return orderUserService.getOrderDetailByOrderId(orderId);
    }
    /**
     * 更新订单状态为2，并查询详情
     * 请求体：{"orderId": 155}
     */
    @RequestMapping("/payOrder")
    public Result<OrderDetailVO> updateStatusTo2AndQuery(@RequestBody Map<String, Object> paramMap) {
        // 解析orderId参数
        Integer orderId = null;
        if (paramMap.get("orderId") != null) {
            orderId = paramMap.get("orderId") instanceof Integer
                    ? (Integer) paramMap.get("orderId")
                    : Integer.parseInt(paramMap.get("orderId").toString());
        }
        return orderUserService.updateStatusTo2AndQuery(orderId);
    }
    /**
     * 查询待付款的订单
     */
    @RequestMapping("/getOrderNoPay")
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus1(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.getOrderListByOutUserIdAndStatus1(paramMap);
    }
    /**
     * 查询待收货的订单
     */
    @RequestMapping("/getOrderToBeReceived")
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus2(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.getOrderListByOutUserIdAndStatus2(paramMap);
    }
    /**
     * 查询已完成的订单
     */
    @RequestMapping("/getOrderSuccess")
    public Result<Map<String, Object>> getOrderListByOutUserIdAndStatus4(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.getOrderListByOutUserIdAndStatus4(paramMap);
    }
}