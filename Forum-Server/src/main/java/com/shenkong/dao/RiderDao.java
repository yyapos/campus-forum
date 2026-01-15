package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Rider;
import com.shenkong.util.Result;
import com.shenkong.vo.RiderApplyVO;
import com.shenkong.vo.RiderListVO;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.util.List;
@Mapper
public interface RiderDao {
    // 查询骑手列表
    IPage<RiderListVO> selectRiderWithBalance(IPage<RiderListVO> page);
    // 根据姓名/手机号查询骑手列表
    IPage<RiderListVO> selectRiderWithBalanceByCondition(IPage<RiderListVO> page, @Param("riderName") String riderName, @Param("tel") String tel);
    //插入骑手基础信息
    int insertRider(Rider rider);
    //查询审核通过（status=2）的骑手
    IPage<Rider> selectAuditPassedRider(IPage<Rider> page);

    //根据带姓名/手机号查询审核通过（status=2）的骑手
    IPage<Rider> selectAuditPassedRiderByCondition(IPage<Rider> page, @Param("riderName") String riderName, @Param("tel") String tel);
    //修改骑手审核状态
    int updateRiderStatus(@Param("riderId") Integer riderId, @Param("status") String status, @Param("remark") String remark);

    //审批提现
    @Update("UPDATE t_rider_apply SET applyStatus = #{auditStatus} WHERE riderApplyId = #{riderApplyId}")
    Integer updateApplyStatus(@Param("riderApplyId") Integer riderApplyId, @Param("auditStatus") String auditStatus);

    //查询提现记录关联的骑手ID
    @Select("SELECT riderId FROM t_rider_apply WHERE riderApplyId = #{riderApplyId}")
    Integer getRiderIdByApplyId(@Param("riderApplyId") Integer riderApplyId);

    //查询提现记录的申请金额
    @Select("SELECT applyMoney FROM t_rider_apply WHERE riderApplyId = #{riderApplyId}")
    BigDecimal getApplyMoneyByApplyId(@Param("riderApplyId") Integer riderApplyId);

    //查询骑手首次提现申请时的余额
    @Select("SELECT withdrawal FROM t_rider_apply WHERE riderId = #{riderId} ORDER BY riderApplyId ASC LIMIT 1")
    BigDecimal getFirstApplyWithdrawal(@Param("riderId") Integer riderId);

    //查询骑手所有审核通过的提现金额总和（applyStatus='2'）
    @Select("SELECT IFNULL(SUM(applyMoney), 0) FROM t_rider_apply WHERE riderId = #{riderId} AND applyStatus = '2'")
    BigDecimal getPassedApplyTotal(@Param("riderId") Integer riderId);

    //查询骑手当前的实时余额
    @Select("SELECT withdrawal FROM t_rider WHERE riderId = #{riderId} AND delflag = '0'")
    BigDecimal getRiderRealWithdrawal(@Param("riderId") Integer riderId);

    //更新骑手的实时余额
    @Update("UPDATE t_rider SET withdrawal = #{newWithdrawal} WHERE riderId = #{riderId} AND delflag = '0'")
    Integer updateRiderRealWithdrawal(@Param("riderId") Integer riderId, @Param("newWithdrawal") BigDecimal newWithdrawal);

    //校验提现记录是否存在
    @Select("SELECT COUNT(1) FROM t_rider_apply WHERE riderApplyId = #{riderApplyId}")
    Integer checkApplyExist(@Param("riderApplyId") Integer riderApplyId);
    //查询某提现申请的申请时余额（withdrawal快照）
    @Select("SELECT withdrawal FROM t_rider_apply WHERE riderApplyId = #{riderApplyId}")
    BigDecimal getApplyWithdrawalByApplyId(@Param("riderApplyId") Integer riderApplyId);

    //查询某骑手在某提现申请提交后，所有已通过的提现总额
    @Select("SELECT IFNULL(SUM(applyMoney), 0) FROM t_rider_apply " +
            "WHERE riderId = #{riderId} AND riderApplyId > #{riderApplyId} " +
            "AND applyStatus = '2'")
    BigDecimal getPassedApplyAfterThis(@Param("riderId") Integer riderId, @Param("riderApplyId") Integer riderApplyId);
    //查询提现记录当前的审批状态（用于校验是否已通过）
    @Select("SELECT applyStatus FROM t_rider_apply WHERE riderApplyId = #{riderApplyId}")
    String getCurrentApplyStatus(@Param("riderApplyId") Integer riderApplyId);
    //逻辑删除骑手（修改delflag为1）
    @Update("UPDATE t_rider SET delflag = '1' WHERE riderId = #{riderId} AND delflag = '0'")
    int deleteRider(@Param("riderId") Integer riderId);

    //校验骑手是否存在（未删除）
    @Select("SELECT COUNT(1) FROM t_rider WHERE riderId = #{riderId} AND delflag = '0'")
    Integer checkRiderExists(@Param("riderId") Integer riderId);
    //动态更新骑手基础信息
    int updateRiderInfo(Rider rider);
    // 根据骑手ID查询骑手详细信息
    Rider selectRiderById(@Param("riderId") Integer riderId);
}
