package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.RiderOrder;
import com.shenkong.util.Result;

public interface RiderOrderService {
    //查询骑手订单
    Result<IPage<RiderOrder>> getAllRiderOrder(Integer pageNum, Integer pageSize);
    // 新增多条件分页查询（接收单个参数）
    Result<IPage<RiderOrder>> getRiderOrderByCondition(
            String serviceName,
            String riderOrderNum,
            String riderName,
            String status,
            Integer pageNum,
            Integer pageSize
    );
}
