package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.*;

import com.shenkong.util.Result;
import com.shenkong.vo.*;

import java.util.List;
import java.math.BigDecimal;

public interface RiderUserService {
    // 骑手登录
    Result<?> riderLogin(String tel, String pwd);
    // 骑手注册
    Result<?> riderRegister(String tel, String pwd, String confirmPwd);
    // 退出登录
    Result<?> logout(String token);
    // 根据riderId查询骑手信息
    Result<RiderInfoVO> getRiderInfoById(Integer riderId, String token);
    // 修改骑手信息
    Result<?> updateRiderInfo(RiderUpdateDTO updateDTO, String token);
    // 根据riderId查询骑手余额
    Result<BigDecimal> getRiderWithdrawalById(Integer riderId, String token);
    // 骑手提现申请
    Result<?> applyWithdrawal(RiderApplyDTO applyDTO, String token);
    // 查询所有提现平台
    Result<List<PlatformVO>> getWithdrawalPlatforms();
    // 提现全部余额
    Result<?> applyAllWithdrawal(Integer riderId, Integer platformId, String token);
    // 根据riderId查询订单数量
    Result<Integer> getRiderOrderCount(Integer riderId, String token);
    // 申请成为骑手
    Result<?> uploadRiderIdCard(RiderImageDTO imageDTO, String token);
    //分页查询骑手通知列表
    Result<IPage<RiderNoticeDTO>> getNoticeListByRiderId(Integer riderId, Integer pageNum, Integer pageSize, String token);
    //查询单条通知详情
    Result<RiderNoticeDTO> getNoticeById(Integer noticeId, String token);
    //查询骑手10公里内的商家待接单订单
    Result<IPage<RiderNearbyOrderVO>> getNearbyWaitOrder(RiderNearbyOrderDTO dto, String token);
    //骑手接单接口
    Result<?> receiveOrder(OrderReceiveDTO dto);
    //分页查询骑手待取货的订单
    Result<IPage<RiderOrderDetailVO>> getRiderOrderStatus6(RiderOrderQueryDTO dto, String token);
    //骑手取货
    Result<?> takeOrderGoods(Integer riderId, Integer orderId);
    //查询骑手配送中的订单
    Result<IPage<RiderSendVO>> getRiderSend(RiderSendDTO dto, String token);
    // 骑手完成送达订单
    Result<?> completeDeliveryOrder(Integer riderId, Integer orderId, String token);
    // 骑手里程
    Result<BigDecimal> getRiderOrderMileage(Integer riderId, String token);
    // 分页查询骑手已完成订单
    Result<IPage<RiderCompletedOrderVO>> getRiderCompletedOrder(RiderCompletedOrderQueryDTO dto, String token);
    //根据riderOrderId查询骑手订单详情
    Result<RiderOrderDetailInfoVO> getRiderOrderDetailById(Integer riderOrderId, String token);
    //查询骑手个人中心信息
    Result<RiderCenterVO> getRiderCenterInfo(Integer riderId, String token);
}