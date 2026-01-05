package com.shenkong.service;

import com.shenkong.dto.RiderApplyDTO;
import com.shenkong.dto.RiderImageDTO;
import com.shenkong.dto.RiderUpdateDTO;
import com.shenkong.entity.Rider;
import com.shenkong.util.Result;
import com.shenkong.vo.PlatformVO;
import com.shenkong.vo.RiderInfoVO;
import java.util.List;
import java.math.BigDecimal;

public interface RiderUserService {
    //骑手登录
    Result<Rider> riderLogin(String tel, String pwd);
    //骑手注册
    Result<?> riderRegister(String tel, String pwd, String confirmPwd);
    //根据riderId查询骑手信息
    Result<RiderInfoVO> getRiderInfoById(Integer riderId);
    //修改骑手信息
    Result<?> updateRiderInfo(RiderUpdateDTO updateDTO);
    //根据riderId查询骑手余额
    Result<BigDecimal> getRiderWithdrawalById(Integer riderId);
    //骑手提现申请
    Result<?> applyWithdrawal(RiderApplyDTO applyDTO);
    //查询所有提现平台
    Result<List<PlatformVO>> getWithdrawalPlatforms();
    //提现全部余额
    Result<?> applyAllWithdrawal(Integer riderId, Integer platformId);
    //根据riderId查询订单数量
    Result<Integer> getRiderOrderCount(Integer riderId);
    //申请成为骑手
    Result<?> uploadRiderIdCard(RiderImageDTO imageDTO);
}