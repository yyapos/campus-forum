package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderCreateByDetailsIdDTO;
import com.shenkong.dto.OrderCreateDTO;
import com.shenkong.dto.OrderDetailsCreateDTO;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.service.OrderUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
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
     * 第一步：创建订单详情
     */
    @RequestMapping("/createOrderDetails")
    public Result<OrderDetailsCreateVO> createOrderDetails(@RequestBody OrderDetailsCreateDTO dto) {
        return orderUserService.createOrderDetails(dto);
    }

    /**
     * 第二步：根据订单详情ID创建订单
     */
    @RequestMapping("/createOrderByDetailsId")
    public Result<OrderCreateVO> createOrderByDetailsId(@RequestBody OrderCreateByDetailsIdDTO dto) {
        return orderUserService.createOrderByDetailsId(dto);
    }
    /**
     * 查询用户的订单
     */
    @RequestMapping("/getStaffOrder")
    public Result<Map<String, Object>> getStaffOrder(@RequestBody Map<String, Object> paramMap) {
        return orderUserService.getStaffOrderByOutUserId(paramMap);
    }
    /**
     * 根据orderId查询订单详情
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
    /**
     * 手动更新订单状态（待付款→待派送）
     */
    @PostMapping("/payOrder")
    public Result<OrderDetailVO> updateOrderStatusToPaid(@RequestBody Map<String, Object> paramMap) {
        Integer outUserId = (Integer) paramMap.get("outUserId");
        Integer orderId = (Integer) paramMap.get("orderId");
        return orderUserService.updateOrderStatusToPaid(outUserId, orderId);
    }
    @PostMapping("/checkOfflineTransaction")
    public Result<Object> checkOfflineTransaction(@RequestBody Map<String, Object> paramMap) {
        Integer serviceId = null;
        try {
            // 处理参数类型：兼容Integer/String类型的serviceId
            Object serviceIdObj = paramMap.get("serviceId");
            if (serviceIdObj == null) {
                return Result.error("serviceId不能为空");
            }
            if (serviceIdObj instanceof Integer) {
                serviceId = (Integer) serviceIdObj;
            } else if (serviceIdObj instanceof String) {
                // 兼容前端传字符串类型的数字
                String serviceIdStr = ((String) serviceIdObj).trim();
                if (!StringUtils.hasText(serviceIdStr)) {
                    return Result.error("serviceId不能为空");
                }
                serviceId = Integer.parseInt(serviceIdStr);
            } else {
                return Result.error("serviceId必须为整数类型");
            }
        } catch (NumberFormatException e) {
            return Result.error("serviceId格式错误，必须为整数");
        }

        return orderUserService.checkOfflineTransactionByServiceId(serviceId);
    }
    /**
     * 线下支付接口：更新订单利润为0、状态1→4、支付方式改为线下支付
     */
    @PostMapping("/offlinePays")
    public Result<Object> offlinePay(@RequestBody Map<String, Object> paramMap) {
        // 解析orderId参数（兼容Integer/String类型）
        Integer orderId = null;
        try {
            Object orderIdObj = paramMap.get("orderId");
            if (orderIdObj == null) {
                return Result.error("orderId不能为空");
            }
            if (orderIdObj instanceof Integer) {
                orderId = (Integer) orderIdObj;
            } else if (orderIdObj instanceof String) {
                String orderIdStr = ((String) orderIdObj).trim();
                if (!StringUtils.hasText(orderIdStr)) {
                    return Result.error("orderId不能为空");
                }
                orderId = Integer.parseInt(orderIdStr);
            } else {
                return Result.error("orderId必须为整数类型");
            }
        } catch (NumberFormatException e) {
            return Result.error("orderId格式错误，必须为整数");
        }

        return orderUserService.offlinePay(orderId);
    }
}