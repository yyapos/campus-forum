package com.shenkong.dao;

import com.shenkong.entity.RiderImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RiderImageDao {
    // 根据骑手ID查询图片（返回该骑手的2张图）
    List<RiderImage> selectByRiderId(@Param("riderId") Integer riderId);
}
