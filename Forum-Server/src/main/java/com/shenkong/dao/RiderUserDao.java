package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.RiderApplyDTO;
import com.shenkong.dto.RiderUpdateDTO;
import com.shenkong.entity.*;
import com.shenkong.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface RiderUserDao {
    //根据手机号查询骑手
    Rider selectRiderByTel(@Param("tel") String tel);
    //骑手注册
    int insertRider(Rider rider);
    //根据riderId查询骑手信息
    RiderInfoVO selectRiderInfoById(@Param("riderId") Integer riderId);
    //根据riderId查询骑手
    Rider selectRiderById(@Param("riderId") Integer riderId);
    //动态修改骑手信息
    int updateRiderInfo(RiderUpdateDTO updateDTO);
    //根据riderId查询骑手余额
    BigDecimal selectRiderWithdrawalById(@Param("riderId") Integer riderId);
    // 校验提现平台是否存在
    Integer countPlatformById(@Param("platformId") Integer platformId);
    // 插入提现申请记录
    int insertRiderApply(RiderApplyDTO applyDTO);
    //查询所有提现平台
    List<PlatformVO> selectAllWithdrawalPlatforms();
    //根据riderId查询订单数量
    Integer selectRiderOrderCount(@Param("riderId") Integer riderId);
    //申请成为骑手
    int insertRiderImage(
            @Param("riderId") Integer riderId,
            @Param("imageType") Integer imageType,
            @Param("imageUrl") String imageUrl
    );

    //更新t_rider的riderName和idCard
    int updateRiderNameAndIdCard(
            @Param("riderId") Integer riderId,
            @Param("riderName") String riderName,
            @Param("idCard") String idCard
    );
    //更新骑手status为1
    int updateRiderStatus(@Param("riderId") Integer riderId, @Param("status") String status);
    //更新骑手remark字段
    int updateRiderRemark(@Param("riderId") Integer riderId, @Param("remark") String remark);
    //校验身份证号是否重复（排除当前骑手）
    Integer countRiderByCardId(@Param("idCard") String idCard, @Param("excludeRiderId") Integer excludeRiderId);
    //分页查询骑手通知列表
    IPage<RiderNotice> selectNoticeListByRiderId(
            IPage<RiderNotice> page,
            @Param("riderId") Integer riderId
    );

    //查询单条通知详情
    RiderNotice selectNoticeById(@Param("noticeId") Integer noticeId);
    //查询所有有效商家
    List<Merchant> selectAllValidMerchant();

    //分页查询商家的待接单订单
    IPage<RiderNearbyOrderVO> selectMerchantWaitOrder(
            Page<RiderNearbyOrderVO> page,
            @Param("merchantIds") List<Integer> merchantIds // 10公里内的商家ID列表
    );

    //查询最新配送规则
    TRiderRule selectLatestRiderRule();
    // 根据订单ID查询订单
    Order selectOrderByOrderId(@Param("orderId") Integer orderId, @Param("delflag") String delflag);
    // 更新订单状态（按订单ID）
    int updateOrderStatusByOrderId(@Param("orderId") Integer orderId, @Param("newStatus") String newStatus);
    //根据商家ID查询商家地址
    String selectMerchantAddressById(@Param("merchantId") Integer merchantId);

    //插入骑手接单记录到t_rider_order
    int insertRiderOrder(
            @Param("riderName") String riderName,
            @Param("serviceName") String serviceName,
            @Param("riderOrderNum") String riderOrderNum,
            @Param("address") String address,
            @Param("orderTime") String orderTime,
            @Param("outUserTel") String outUserTel,
            @Param("riderTel") String riderTel,
            @Param("riderProfit") BigDecimal riderProfit,
            @Param("status") String status,
            @Param("riderId") Integer riderId,
            @Param("riderOrderMileage") BigDecimal riderOrderMileage
    );
    //分页查询骑手已接单（status=6）的订单
    IPage<RiderOrderDetailVO> selectRiderOrderByStatus6(
            Page<RiderOrderDetailVO> page,
            @Param("riderId") Integer riderId
    );

    //根据订单编号查询订单的下单时间
    LocalDateTime selectOrderTimeByNum(@Param("orderNum") String orderNum);
    // 查询t_rider_order表中该orderId的记录数
    Integer countRiderOrderByOrderId(@Param("orderId") Integer orderId);
    // 根据订单ID查询t_order表的订单状态
    String selectOrderStatusByOrderId(@Param("orderId") Integer orderId);
    // 更新t_rider_order表的status字段（按订单ID）
    int updateRiderOrderStatusByOrderId(@Param("orderId") Integer orderId, @Param("status") String status);

    //分页查询骑手派送中的订单
    IPage<RiderSendVO> selectRiderSend(
            Page<RiderSendVO> page,
            @Param("riderId") Integer riderId
    );
    // 根据订单ID查询骑手收益
    BigDecimal selectRiderProfitByOrderId(@Param("orderId") Integer orderId);

    // 更新骑手订单为完成状态，并设置完成时间（按订单ID）
    int updateRiderOrderCompleteStatusByOrderId(
            @Param("orderId") Integer orderId,
            @Param("status") String status,
            @Param("completeTime") LocalDateTime completeTime
    );

    // 累加商家总收益
    int addMerchantTotalIncome(
            @Param("merchantId") Integer merchantId,
            @Param("merchantProfit") BigDecimal merchantProfit
    );

    // 累加骑手余额
    int addRiderWithdrawal(
            @Param("riderId") Integer riderId,
            @Param("riderProfit") BigDecimal riderProfit
    );
    //根据riderId查询骑手里程
    BigDecimal selectRiderOrderMileage(@Param("riderId")  Integer riderId);
    // 分页查询骑手已完成订单（status=4）
    IPage<RiderCompletedOrderVO> selectRiderCompletedOrder(
            Page<RiderCompletedOrderVO> page,
            @Param("riderId") Integer riderId);

    // 根据订单编号查询orderTime和completeTime
    @Select("SELECT " +
            "o.orderTime, " +
            "ro.completeTime " +
            "FROM t_rider_order ro " +
            "LEFT JOIN t_order o ON ro.riderOrderNum = o.orderNum " +
            "WHERE ro.riderOrderNum = #{orderNum}")
    Map<String, LocalDateTime> selectOrderCompleteTimeByNum(@Param("orderNum") String orderNum);
    //根据riderOrderId查询t_rider_order详情
    RiderOrder selectRiderOrderById(@Param("riderOrderId") Integer riderOrderId);
    //根据订单编号查询t_order详情
    Order selectOrderByOrderNum(@Param("orderNum") String orderNum, @Param("delflag") String delflag);
    //查询骑手个人中心信息
    RiderCenterVO selectRiderCenterInfo(@Param("riderId") Integer riderId);
    //插入骑手注册成功的系统通知
    int insertRiderRegisterNotice(@Param("riderId") Integer riderId);
}