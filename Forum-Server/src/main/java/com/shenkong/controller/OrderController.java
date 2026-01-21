package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderStatusDTO;
import com.shenkong.dto.ServiceOrderDTO;
import com.shenkong.entity.Order;
import com.shenkong.service.OrderService;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    //查询全部服务人员订单
    @RequestMapping("/getAllServiceStaffOrder")
    public Result<IPage<Order>> getAllServiceStaffOrders(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return orderService.getAllServiceStaffOrders(pageNum, pageSize);
    }
    //多条件组合查询服务人员订单
    @RequestMapping("/getServiceStaffOrdersByCondition")
    public Result<IPage<Order>> queryServiceStaffOrdersByCondition(@RequestBody Map<String, Object> paramMap) {
        // 分页参数（默认1页10条）
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;

        // 查询条件参数（为空则不参与过滤）
        String orderInfo = paramMap.get("orderInfo") != null ? (String) paramMap.get("orderInfo") : "";
        String orderNum = paramMap.get("orderNum") != null ? (String) paramMap.get("orderNum") : "";
        String serviceStaffName = paramMap.get("serviceStaffName") != null ? (String) paramMap.get("serviceStaffName") : "";
        String orderStatus = paramMap.get("orderStatus") != null ? (String) paramMap.get("orderStatus") : "";

        // 调用Service查询（传递分页参数+条件参数）
        return orderService.queryOrdersByFlexibleCondition(pageNum, pageSize, orderInfo, orderNum, serviceStaffName, orderStatus);
    }
    //查询订单组对应的所有状态信息
    @RequestMapping("/getOrderGroupStatusList")
    public Result<List<OrderStatusDTO>> getOrderGroupStatusList() {
        return orderService.getOrderGroupStatusList();
    }
    //根据orderId查询订单全部信息
    @RequestMapping("/getServiceOrderFullInfo")
    public Result<Order> getOrderFullInfoByPost(@RequestBody Map<String, Object> paramMap) {
        Integer orderId = paramMap.get("orderId") != null ? (Integer) paramMap.get("orderId") : null;
        return orderService.getOrderFullInfoById(orderId);
    }
    //根据orderId删除订单
    @RequestMapping("/deleteOrder")
    public Result<String> deleteOrderByPost(@RequestBody Map<String, Object> paramMap) {
        Integer orderId = paramMap.get("orderId") != null ? (Integer) paramMap.get("orderId") : null;
        return orderService.deleteOrderById(orderId);
    }
    // 修改订单状态接口（仅传dkey）
//    @RequestMapping("/updateOrderStatus")
//    public Result<String> updateOrderStatus(@RequestBody Map<String, Object> paramMap) {
//        Integer orderId = paramMap.get("orderId") != null ? (Integer) paramMap.get("orderId") : null;
//        String newOrderStatus = (String) paramMap.get("newOrderStatus");
//        return orderService.updateOrderStatus(orderId, newOrderStatus);
//    }
    //查询全部商家订单
    @RequestMapping("/merchantOrders")
    public Result<IPage<Order>> getMerchantOrders(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return orderService.getMerchantOrders(pageNum, pageSize);
    }
    //商家订单多条件灵活查询
    @RequestMapping("/merchantQueryFlexible")
    public Result<IPage<Order>> queryMerchantOrdersByPost(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : null;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : null;
        String orderInfo = (String) paramMap.getOrDefault("orderInfo", null);
        String orderNum = (String) paramMap.getOrDefault("orderNum", null);
        String merchantName = (String) paramMap.getOrDefault("merchantName", null); // 商家名称
        String orderStatus = (String) paramMap.getOrDefault("orderStatus", null);
        return orderService.queryMerchantOrdersByFlexibleCondition(pageNum, pageSize, orderInfo, orderNum, merchantName, orderStatus);
    }
    //根据orderId查询商家订单详情
    @RequestMapping("/merchantGetById")
    public Result<Order> getMerchantOrderByPost(@RequestBody Map<String, Object> paramMap) {
        Integer orderId = paramMap.get("orderId") != null ? (Integer) paramMap.get("orderId") : null;
        return orderService.getMerchantOrderById(orderId);
    }



    /**
     * 服务大厅 - 获取待接单列表
     */
    @RequestMapping("/getWaitingServiceOrders")
    public Result<List<ServiceOrderDTO>> getWaitingServiceOrders(@RequestBody Map<String, Object> paramMap) {
        // 提取校区ID
        Integer currentSchoolId = paramMap.get("currentSchoolId") != null ? (Integer) paramMap.get("currentSchoolId") : null;
        Integer outUserId = paramMap.get("outUserId") != null ? (Integer) paramMap.get("outUserId") : null;
        System.out.println(outUserId);
        // 调用 Service
        return orderService.getWaitingServiceOrders(currentSchoolId, outUserId);
    }
    /**
     * 服务大厅 - 接单
     * 场景：微信小程序端，服务人员点击接单按钮
     */
    @RequestMapping("/acceptOrder")
    public Result<String> acceptOrder(@RequestBody Map<String, Object> paramMap) {
        Integer orderId = (Integer) paramMap.get("orderId");
        Integer staffId = (Integer) paramMap.get("staffId");
        return orderService.acceptOrder(orderId, staffId);
    }

    /**
     * 服务人员确认送达接口
     * 场景：服务人员送达目的地后点击按钮，触发订单完成及收益结算
     * 请求参数：{"orderId": 155, "staffId": 2}
     */
    @RequestMapping("/finishOrder")
    public Result<String> finishOrder(@RequestBody Map<String, Object> paramMap) {
        // 1. 从参数 Map 中提取数据
        // 使用 Integer 强转，并进行非空安全处理
        Integer orderId = paramMap.get("orderId") != null ? (Integer) paramMap.get("orderId") : null;
        Integer staffId = paramMap.get("staffId") != null ? (Integer) paramMap.get("staffId") : null;

        // 2. 调用 Service 层执行逻辑 (状态 2 -> 4 及资金结算)
        return orderService.finishOrder(orderId, staffId);
    }
    /**
     * 服务人员 - 查看自己的订单列表（服务中 & 已完成）
     * 场景：微信小程序端，切换“服务中”和“已完成”Tab
     * 请求方式：GET
     * 请求路径示例：/order/getServiceStaffMyOrders?staffId=2&type=2
     */
    @GetMapping("/getServiceStaffMyOrders")
    public Result<List<ServiceOrderDTO>> getServiceStaffMyOrders(
            @RequestParam Integer staffId,
            @RequestParam Integer type) { // 2:服务中, 3:已完成

        // 1. 基础参数校验
        if (staffId == null || type == null) {
            return Result.error("服务人员ID和查询类型不能为空");
        }

        // 2. 调用 Service 层逻辑 (内部处理状态码 2 或 4 的过滤)
        return orderService.getServiceStaffMyOrders(staffId, type);
    }



    // 用户端订单
    /**
     * 获取当前用户的外卖订单列表
     * @param outUserId 当前登录用户ID
     * @param type 订单分类 (0:全部, 1:待付款, 2:待收货, 3:已完成)
     * @return 返回 TakeoutOrderListVO 集合，包含商家名、金额及商品预览
     */
    @GetMapping("/getTakeoutList")
    public Result<List<TakeoutOrderListVO>> getTakeoutList(
            @RequestParam Integer outUserId,
            @RequestParam Integer type) {
        // 调用 Service 层处理状态映射与 serviceStaffId IS NULL 的过滤逻辑
        return orderService.getTakeoutOrderList(outUserId, type);
    }

    /**
     * 获取外卖订单详细回显信息
     * @param orderId 订单主键ID
     * @return 返回 TakeoutOrderDetailVO，包含收货地址、联系电话、备注及费用明细
     */
    @GetMapping("/getTakeoutDetail")
    public Result<TakeoutOrderDetailVO> getTakeoutDetail(@RequestParam Integer orderId) {
        // 调用 Service 层组装主表信息、字典状态、地址电话及商品快照
        return orderService.getTakeoutOrderDetail(orderId);
    }


    // 商家端订单
    /**
     * 商家端 - 获取外卖订单管理列表
     * 场景：商家在小程序/App点击“待出餐”、“待取货”等 Tab 切换
     * 请求方式：GET
     * 参数：merchantId (商家ID), type (1:待出餐, 2:待取货, 3:配送中, 4:已完成)
     */
    @GetMapping("/getMerchantTakeoutOrderList")
    public Result<List<MerchantTakeoutOrderVO>> getMerchantTakeoutOrderList(
            @RequestParam Integer merchantId,
            @RequestParam Integer type) {

        // 1. 基础参数非空校验
        if (merchantId == null || type == null) {
            return Result.error("商家ID和查询类型不能为空");
        }

        // 2. 调用 Service 层执行逻辑
        // 内部会自动处理：
        // - 状态码物理映射 (3, 6, 7, 4)
        // - 顶部文字字典映射 (如 3 映射为字典 5 的“待出餐”)
        // - 底部状态描述文案生成
        // - 商品详情(goodsItems)的查询与填充
        return orderService.getMerchantTakeoutOrderList(merchantId, type);
    }

    /**
     * 商家端 - 确认出餐完成
     * 场景：商家在“待出餐”列表点击蓝色的【出餐完成】按钮
     * 作用：订单状态由 3(待接单/制作中) 转为 6(已出餐/待取货)
     */
    @PostMapping("/finishPreparation")
    public Result<String> finishPreparation(@RequestParam Integer orderId, @RequestParam Integer merchantId) {
        // 基础参数校验
        if (orderId == null || merchantId == null) {
            return Result.error("参数不完整，操作失败");
        }
        return orderService.finishPreparation(orderId, merchantId);
    }

    /**
     * 商家端计算今日收益
     */
     @GetMapping("/getTodayEarnings")
    public Result<Double> getTodayEarnings(@RequestParam Integer merchantId) {
       return orderService.getTodayEarnings(merchantId);
    }

    @GetMapping("/getAllEarnings")
    public Result<Double> getAllEarnings(@RequestParam Integer merchantId) {
        return orderService.getAllEarnings(merchantId);
    }

    /**
     * 获取商家进行中的订单列表
     * 涵盖：待出餐、待取货、配送中
     */
    @GetMapping("/getMerchantOngoingOrders")
    public Result<List<MerchantTakeoutOrderVO>> getMerchantOngoingOrders(@RequestParam Integer merchantId) {
        return orderService.getMerchantOngoingOrderList(merchantId);
    }




    // 合伙人端 统计商户订单信息

    /**
     * 首页统计（今日/累计订单）
     */
    @GetMapping("/stats")
    public Result<PartnerStatsVO> getStats(@RequestParam("partnerId") Integer partnerId) {
        if (partnerId == null || partnerId < 1) {
            return Result.error("合伙人ID缺失");
        }
        // 调用 Service，直接透传返回的 Result<PartnerStatsVO>
        return orderService.getPartnerMerchantOrderStats(partnerId);
    }

    /**
     * 合伙人端：获取下属商家所有订单明细列表 (App端直接加载)
     * 请求方式：GET
     */
    @GetMapping("/partnerOrderList")
    public Result<List<PartnerOrderVO>> getPartnerOrderList(@RequestParam("partnerId") Integer partnerId) {
        if (partnerId == null || partnerId < 1) {
            return Result.error("获取列表失败：合伙人ID缺失或非法");
        }
        return orderService.getPartnerOrderList(partnerId);
    }
    /**
     * 获取合伙人旗下的商家列表
     */
    @GetMapping("/merchants")
    public Result<List<PartnerMerchantVO>> getMerchants(@RequestParam Integer partnerId) {
        return orderService.getMerchantListByPartner(partnerId);
    }
    /**
     * 合伙人端：获取商家今日数据详情（蓝色卡片数据）
     */
    @GetMapping("/merchantTodayData")
    public Result<MerchantDataVO> getMerchantTodayData(@RequestParam Integer merchantId) {
        return orderService.getMerchantTodayData(merchantId);
    }
}
