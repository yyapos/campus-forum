package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderApplyDao;
import com.shenkong.service.RiderApplyService;
import com.shenkong.util.Result;
import com.shenkong.vo.RiderApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RiderApplyServiceImpl implements RiderApplyService {

    @Autowired
    private RiderApplyDao riderApplyDao;

    @Override
    public Result<IPage<RiderApplyVO>> getRiderApplyList(Integer pageNum, Integer pageSize) {
        IPage<RiderApplyVO> page = new Page<>(pageNum, pageSize);
        IPage<RiderApplyVO> resultPage = riderApplyDao.selectRiderApplyList(page);

        if (resultPage.getRecords().isEmpty()) {
            return Result.success(resultPage);
        }
        return Result.success(resultPage);
    }
}
