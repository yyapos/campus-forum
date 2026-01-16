package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.vo.RiderApplyVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface RiderApplyDao {
    //查询骑手提现记录
    IPage<RiderApplyVO> selectRiderApplyList(IPage<RiderApplyVO> page);
    // 带骑手姓名/手机号条件的提现申请列表查询
    IPage<RiderApplyVO> selectRiderApplyListByCondition(
            IPage<RiderApplyVO> page,
            @Param("riderName") String riderName,
            @Param("tel") String tel
    );
}
