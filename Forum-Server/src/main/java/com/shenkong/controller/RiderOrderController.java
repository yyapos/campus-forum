package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.RiderOrder;
import com.shenkong.service.RiderOrderService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/riderOrder")
public class RiderOrderController {
    @Autowired
    private RiderOrderService riderOrderService;
    //查询骑手订单
    @RequestMapping("/getAllOrderList")
    public Result<IPage<RiderOrder>> getAllOrderList(@RequestBody Map<String, Object> paramMap) {
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        return riderOrderService.getAllRiderOrder(pageNum,pageSize);
    }
    // 多条件查询骑手订单
    @RequestMapping("/getOrderListByCondition")
    public Result<IPage<RiderOrder>> queryRiderOrder(@RequestBody Map<String,Object> paramMap){
        Integer pageNum = paramMap.get("pageNum") != null ? (Integer) paramMap.get("pageNum") : 1;
        Integer pageSize = paramMap.get("pageSize") != null ? (Integer) paramMap.get("pageSize") : 10;
        String serviceName = (String) paramMap.get("serviceName");
        String riderOrderNum = (String) paramMap.get("riderOrderNum");
        String riderName = (String) paramMap.get("riderName");
        String status = (String) paramMap.get("status");
        return riderOrderService.getRiderOrderByCondition(serviceName,riderOrderNum,riderName,status,pageNum,pageSize);
    }
}
