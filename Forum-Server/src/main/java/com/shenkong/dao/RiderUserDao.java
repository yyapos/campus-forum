package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.RiderApplyDTO;
import com.shenkong.dto.RiderUpdateDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.Rider;
import com.shenkong.entity.RiderNotice;
import com.shenkong.entity.TRiderRule;
import com.shenkong.vo.PlatformVO;
import com.shenkong.vo.RiderInfoVO;
import com.shenkong.vo.RiderNearbyOrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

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
    /**
     * 查询所有有效商家（未删除、审核通过）
     */
    List<Merchant> selectAllValidMerchant();

    /**
     * 分页查询商家的待接单订单（serviceStaffId=null、orderStatus=3）
     */
    IPage<RiderNearbyOrderVO> selectMerchantWaitOrder(
            Page<RiderNearbyOrderVO> page,
            @Param("merchantIds") List<Integer> merchantIds // 10公里内的商家ID列表
    );

    /**
     * 查询最新配送规则
     */
    TRiderRule selectLatestRiderRule();
}