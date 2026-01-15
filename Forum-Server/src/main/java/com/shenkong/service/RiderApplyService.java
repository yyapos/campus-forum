package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.util.Result;
import com.shenkong.vo.RiderApplyVO;

public interface RiderApplyService {
    /**
     * 分页查询骑手提现记录
     */
    Result<IPage<RiderApplyVO>> getRiderApplyList(Integer pageNum, Integer pageSize);
    //带骑手姓名/手机号条件的提现列表查询
    Result<IPage<RiderApplyVO>> getRiderApplyListByCondition(String riderName, String tel, Integer pageNum, Integer pageSize);
}
