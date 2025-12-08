package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Rider;
import com.shenkong.util.Result;
import org.apache.ibatis.annotations.*;

import java.util.List;
@Mapper
public interface RiderDao {
    //查询骑手列表
    IPage<Rider> selectRiderWithBalance(IPage<Rider> page);
    //根据姓名/手机号查询骑手列表
    IPage<Rider> selectRiderWithBalanceByCondition(IPage<Rider> page, @Param("riderName") String riderName, @Param("tel") String tel);
    //插入骑手基础信息
    int insertRider(Rider rider);
    //查询审核通过（status=2）的骑手
    IPage<Rider> selectAuditPassedRider(IPage<Rider> page);

    //根据带姓名/手机号查询审核通过（status=2）的骑手
    IPage<Rider> selectAuditPassedRiderByCondition(IPage<Rider> page, @Param("riderName") String riderName, @Param("tel") String tel);
    //修改骑手审核状态
    int updateRiderStatus(@Param("riderId") Integer riderId, @Param("status") String status);

    @Update("update t_rider_apply set applyStatus = 1 and isAccess = 1 where riderApplyId = #{id}")
    Integer updateStatusAndIsAccess(int id);

    @Select("select (withdrawal - applyMoney) from t_rider_apply where applyStatus = 1 and isAccess =  1 order by riderApplyId desc limit 1")
    Double getPre(int id);

    @Update("update t_rider_apply set withdrawal = #{x} where applyStatus = 0 and isAccess = 0")
    Result<Integer> updateWithdraw(double x);
}
