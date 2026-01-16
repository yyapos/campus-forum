package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Rider;
import com.shenkong.util.Result;
import com.shenkong.vo.RiderApplyVO;
import com.shenkong.vo.RiderListVO;

import java.math.BigDecimal;
import java.util.Map;

public interface RiderService {
    //查询骑手列表
    Result<IPage<RiderListVO>> getRiderWithBalancePage(Integer pageNum, Integer pageSize);
    //根据姓名/手机号查询骑手列表
    Result<IPage<RiderListVO>> getRiderWithBalanceByCondition(String riderName, String tel, Integer pageNum, Integer pageSize);
    //新增骑手
    Result<?> addRider(Rider rider);
    //查询审核通过（status=2）的骑手
    Result<IPage<Rider>> getAuditPassedRiderPage(Integer pageNum, Integer pageSize);
    //根据姓名/手机号查询审核通过（status=2）的骑手
    Result<IPage<Rider>> getAuditPassedRiderByCondition(String riderName, String tel, Integer pageNum, Integer pageSize);
    //修改骑手审核状态
    // RiderService.java
    Result<?> updateRiderStatus(Integer riderId, String status, String remark); // 新增remark参数
    //审批提现申请
    Result<?> auditApply(Map<String, Object> paramMap);
    //删除骑手（逻辑删除）
    Result<?> deleteRider(Integer riderId);
    //修改骑手基础信息（支持改一个或多个字段）
    Result<?> updateRiderInfo(Rider rider);
    // 根据骑手ID查询骑手详细信息
    Result<Rider> getRiderById(Integer riderId);
}
