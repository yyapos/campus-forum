package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderCreateDTO;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.service.OrderUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.OrderCreateVO;
import com.shenkong.vo.OrderDetailVO;
import com.shenkong.vo.OrderStaffPageVO;
import com.shenkong.vo.PayOrderResultVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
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
     * 获取支付参数（仅调Service，无业务逻辑）
     * 请求体：{"orderId": 155, "outUserId": 1}
     */
    @RequestMapping("/getPayParams")
    public Result<Map<String, String>> getPayParams(@RequestBody Map<String, Object> paramMap) {
        // 仅调用Service，所有逻辑下沉，完全符合Result类规范
        return orderUserService.getPayParams(paramMap);
    }

    /**
     * 微信支付回调（仅调Service，无业务逻辑）
     * 注意：回调接口返回的是字符串（微信要求的格式），不是Result
     */
    @PostMapping("/wechatPayNotify")
    public String wechatPayNotify(HttpServletRequest request) {
        // 新增：校验是否是微信的真实回调请求（通过请求头）
        String wechatPaySignature = request.getHeader("Wechatpay-Signature");
        if (wechatPaySignature == null || wechatPaySignature.trim().isEmpty()) {
            // 非微信请求，返回SUCCESS，避免日志干扰
            return "{\"code\":\"SUCCESS\",\"message\":\"非微信回调，忽略\"}";
        }

        // 以下是原有逻辑，仅处理微信的真实请求
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(request.getInputStream(), "UTF-8"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } catch (IOException e) {
            return "{\"code\":\"FAIL\",\"message\":\"读取回调数据失败\"}";
        }
        return orderUserService.handleWechatPayNotify(sb.toString());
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
        // 解析参数
        Integer outUserId = (Integer) paramMap.get("outUserId");
        Integer orderId = (Integer) paramMap.get("orderId");
        // 调用service方法
        return orderUserService.updateOrderStatusToPaid(outUserId, orderId);
    }
}