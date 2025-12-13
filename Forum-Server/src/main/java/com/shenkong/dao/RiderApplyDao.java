package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.vo.RiderApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RiderApplyDao {
    //查询骑手提现记录
    IPage<RiderApplyVO> selectRiderApplyList(IPage<RiderApplyVO> page);
}
