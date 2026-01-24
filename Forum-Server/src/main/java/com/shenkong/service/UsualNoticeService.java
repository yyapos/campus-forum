package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.RiderNoticeDTO;
import com.shenkong.util.Result;

public interface UsualNoticeService {
    //查询所有通知列表
    Result<IPage<RiderNoticeDTO>> getNoticeAllList(Integer pageNum, Integer pageSize);
    // 查询单条通知详情
    Result<RiderNoticeDTO> getNoticeAllDetail(Integer noticeId);
}
