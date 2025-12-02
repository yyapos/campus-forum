package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.entity.Order;
import com.shenkong.service.OrderService;
import com.shenkong.util.Result;
import com.shenkong.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    /**
     * 分页查询合伙人列表（默认返回上级合伙人姓名）
     * @param -pageNum 页码（默认1）
     * @param -pageSize 每页条数（默认10）
     * @return 统一Result结果
     */
    @RequestMapping("/getAllServiceStaffOrder")
    public Result<IPage<OrderVO>> getAllServiceStaffOrders(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return orderService.getAllServiceStaffOrders(pageNum, pageSize);
    }
    /**
     * 多条件组合查询服务人员订单（支持单独/组合/无条件查询）
     * @param paramMap 接收查询参数：
     *                 pageNum: 页码（默认1）
     *                 pageSize: 每页条数（默认10）
     *                 orderInformation: 订单信息（模糊查询）
     *                 orderNum: 订单编号（模糊查询）
     *                 serviceStaffName: 服务人员名称（模糊查询）
     *                 auditStatusName: 订单状态（字典名称，如“待审核”）
     */
    @RequestMapping("/queryServiceStaffOrdersByCondition")
    public Result<IPage<OrderVO>> queryServiceStaffOrdersByCondition(@RequestBody Map<String, Object> paramMap) {
        // 分页参数（默认1页10条）
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;

        // 查询条件参数（为空则不参与过滤）
        String orderInformation = paramMap.get("orderInformation") != null ? (String) paramMap.get("orderInformation") : "";
        String orderNum = paramMap.get("orderNum") != null ? (String) paramMap.get("orderNum") : "";
        String serviceStaffName = paramMap.get("serviceStaffName") != null ? (String) paramMap.get("serviceStaffName") : "";
        String orderStatus = paramMap.get("orderStatus") != null ? (String) paramMap.get("orderStatus") : "";

        // 调用Service查询（传递分页参数+条件参数）
        return orderService.queryServiceStaffOrdersByCondition(pageNum, pageSize, orderInformation, orderNum, serviceStaffName, orderStatus);
    }
    /**
     * 查询订单组对应的所有状态信息
     */
    @RequestMapping("/getOrderGroupStatusList")
    public Result<List<Order>> getOrderGroupStatusList() {
        return orderService.getOrderGroupStatusList();
    }
    /**
     * 根据orderId查询订单全部信息
     */
    @RequestMapping("/getOrderFullInfo")
    public Result<Order> getOrderFullInfoByPost(@RequestBody Map<String, Object> paramMap) {
        Integer orderId = paramMap.get("orderId") != null ? (Integer) paramMap.get("orderId") : null;
        return orderService.getOrderFullInfoByOrderId(orderId);
    }
    /**
     * 根据orderId删除订单
     */
    @RequestMapping("/deleteOrder")
    public Result<String> deleteOrderByPost(@RequestBody Map<String, Object> paramMap) {
        Integer orderId = paramMap.get("orderId") != null ? (Integer) paramMap.get("orderId") : null;
        return orderService.deleteOrderById(orderId);
    }
}
