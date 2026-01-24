package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.RiderNotice;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UsualNoticeDao {
    // 分页查询所有通知列表
    IPage<RiderNotice> selectNoticeAllList(IPage<RiderNotice> page);
}
