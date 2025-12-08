package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.RiderOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RiderOrderDao extends BaseMapper<RiderOrder> {
    //查询骑手订单
    IPage<RiderOrder> selectRiderOrderPage(IPage<RiderOrder> page);
    //根据条件查询骑手订单
    IPage<RiderOrder> selectRiderOrderByCondition(
            IPage<RiderOrder> page,
            @Param("serviceName") String serviceName,
            @Param("riderOrderNum") String riderOrderNum,
            @Param("riderName") String riderName,
            @Param("status") String status
    );
}
