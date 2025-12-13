package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.service.OrderUserService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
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
}