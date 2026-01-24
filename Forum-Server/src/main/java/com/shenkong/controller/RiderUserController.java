package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.*;
import com.shenkong.entity.Rider;
import com.shenkong.service.RiderUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/riderUser")
public class RiderUserController {
    @Autowired
    private RiderUserService riderUserService;

    //骑手登录
    @RequestMapping("/login")
    public Result<?> riderLogin(@RequestBody Map<String, Object> paramMap) {
        String tel = (String) paramMap.get("tel");
        String pwd = (String) paramMap.get("pwd");
        return riderUserService.riderLogin(tel, pwd);
    }

    //骑手注册
    @RequestMapping("/register")
    public Result<?> riderRegister(@RequestBody Map<String, Object> paramMap) {
        String tel = (String) paramMap.get("tel");
        String pwd = (String) paramMap.get("pwd");
        String confirmPwd = (String) paramMap.get("confirmPwd");
        return riderUserService.riderRegister(tel, pwd, confirmPwd);
    }

    //退出登录
    @RequestMapping("/logout")
    public Result<?> logout(HttpServletRequest request) {
        String token = request.getHeader("token");
        return riderUserService.logout(token);
    }

    //根据riderId查询骑手指定信息
    @RequestMapping("/getRiderInfoById")
    public Result<RiderInfoVO> getRiderInfoById(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderUserService.getRiderInfoById(riderId, token);
    }

    //修改骑手信息
    @RequestMapping("/updateRiderInfo")
    public Result<?> updateRiderInfo(@ModelAttribute RiderUpdateDTO updateDTO, HttpServletRequest request) {
        String token = request.getHeader("token");
        return riderUserService.updateRiderInfo(updateDTO, token);
    }

    //根据riderId查询骑手余额
    @RequestMapping("/getRiderWithdrawalById")
    public Result<BigDecimal> getRiderWithdrawalById(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderUserService.getRiderWithdrawalById(riderId, token);
    }

    //骑手提现申请接口
    @RequestMapping("/applyWithdrawal")
    public Result<?> applyWithdrawal(@RequestBody RiderApplyDTO applyDTO, HttpServletRequest request) {
        String token = request.getHeader("token");
        return riderUserService.applyWithdrawal(applyDTO, token);
    }

    //查询所有提现平台
    @RequestMapping("/getWithdrawalPlatforms")
    public Result<List<PlatformVO>> getWithdrawalPlatforms() {
        return riderUserService.getWithdrawalPlatforms();
    }

    //提现全部余额
    @RequestMapping("/applyAllWithdrawal")
    public Result<?> applyAllWithdrawal(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        Integer platformId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
            platformId = Integer.parseInt(paramMap.get("platformId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID/平台ID格式错误，必须为整数");
        }
        return riderUserService.applyAllWithdrawal(riderId, platformId, token);
    }

    //根据riderId查询订单数量
    @RequestMapping("/getRiderOrderCount")
    public Result<Integer> getRiderOrderCount(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderUserService.getRiderOrderCount(riderId, token);
    }

    //申请成为骑手
    @RequestMapping("/uploadRiderIdCard")
    public Result<?> uploadRiderIdCard(@ModelAttribute RiderImageDTO imageDTO, HttpServletRequest request) {
        String token = request.getHeader("token");
        return riderUserService.uploadRiderIdCard(imageDTO, token);
    }
    //查询骑手通知列表
    @RequestMapping("/noticeList")
    public Result<IPage<RiderNoticeDTO>> getNoticeList(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        Integer pageNum = 1; // 默认页码
        Integer pageSize = 10; // 默认每页条数
        try {
            // 提取参数（兼容现有类型转换风格）
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
            if (paramMap.get("pageNum") != null) {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString());
            }
            if (paramMap.get("pageSize") != null) {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString());
            }
        } catch (Exception e) {
            return Result.error("参数格式错误：骑手ID/页码/每页条数必须为整数");
        }
        return riderUserService.getNoticeListByRiderId(riderId, pageNum, pageSize, token);
    }

    //查询单条骑手通知详情
    @RequestMapping("/noticeDetail")
    public Result<RiderNoticeDTO> getNoticeDetail(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer noticeId = null;
        try {
            noticeId = Integer.parseInt(paramMap.get("noticeId").toString());
        } catch (Exception e) {
            return Result.error("通知ID格式错误，必须为整数");
        }
        return riderUserService.getNoticeById(noticeId, token);
    }

    //查询骑手10公里内的商家待接单订单
    @RequestMapping("/nearbyWaitOrder")
    public Result<IPage<RiderNearbyOrderVO>> getNearbyWaitOrder(@RequestBody RiderNearbyOrderDTO dto, @RequestHeader(value = "token", required = false) String token) {
        return riderUserService.getNearbyWaitOrder(dto, token);
    }
    //骑手接单
    @PostMapping("/receive")
    public Result<?> receiveOrder(@RequestBody OrderReceiveDTO dto) {
        return riderUserService.receiveOrder(dto);
    }
    //分页查询骑手已接单
    @PostMapping("/acceptedOrder")
    public Result<IPage<RiderOrderDetailVO>> getRiderOrderStatus6(@RequestBody RiderOrderQueryDTO dto, @RequestHeader(value = "token", required = false) String token) {
        return riderUserService.getRiderOrderStatus6(dto, token);
    }
    //骑手取货
    @RequestMapping("/takeGoods")
    public Result<?> takeOrderGoods(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = Integer.parseInt(paramMap.get("riderId").toString());
        Integer orderId = Integer.parseInt(paramMap.get("orderId").toString());
        return riderUserService.takeOrderGoods(riderId, orderId);
    }
    //查询骑手配送中的订单
    @PostMapping("/riderSend")
    public Result<IPage<RiderSendVO>> getRiderSend(@RequestBody RiderSendDTO dto, @RequestHeader(value = "token", required = false) String token) {
        return riderUserService.getRiderSend(dto, token);
    }
    // 骑手完成送达订单
    @RequestMapping("/completeDelivery")
    public Result<?> completeDelivery(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        Integer orderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
            orderId = Integer.parseInt(paramMap.get("orderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误（必须为整数）或订单ID为空/格式错误");
        }
        return riderUserService.completeDeliveryOrder(riderId, orderId, token);
    }
    //根据riderId查询骑手里程
    @RequestMapping("/getRiderOrderMileage")
    public Result<BigDecimal> getRiderOrderMileage(@RequestBody Map<String,Object> paramMap,HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        try{
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        }catch (Exception e){
            return Result.error("骑手ID格式错误,必须为整数");
        }
        return riderUserService.getRiderOrderMileage(riderId, token);
    }
    // 分页查询骑手已完成订单
    @PostMapping("/completedOrder")
    public Result<IPage<RiderCompletedOrderVO>> getRiderCompletedOrder(
            @RequestBody RiderCompletedOrderQueryDTO dto,
            @RequestHeader(value = "token", required = false) String token) {
        return riderUserService.getRiderCompletedOrder(dto, token);
    }
    //根据riderOrderId查询骑手订单详情
    @RequestMapping("/getRiderOrderDetailById")
    public Result<RiderOrderDetailInfoVO> getRiderOrderDetailById(
            @RequestBody Map<String, Object> paramMap,
            HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderOrderId = null;
        try {
            riderOrderId = Integer.parseInt(paramMap.get("riderOrderId").toString());
        } catch (Exception e) {
            return Result.error("骑手订单ID格式错误，必须为整数");
        }
        return riderUserService.getRiderOrderDetailById(riderOrderId, token);
    }
    //查询骑手个人中心信息
    @RequestMapping("/centerInfo")
    public Result<RiderCenterVO> getRiderCenterInfo(@RequestBody Map<String, Object> paramMap, HttpServletRequest request) {
        String token = request.getHeader("token");
        Integer riderId = null;
        try {
            riderId = Integer.parseInt(paramMap.get("riderId").toString());
        } catch (Exception e) {
            return Result.error("骑手ID格式错误，必须为整数");
        }
        return riderUserService.getRiderCenterInfo(riderId, token);
    }
}