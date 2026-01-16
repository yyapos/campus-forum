package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderApplyDao;
import com.shenkong.dao.RiderDao;
import com.shenkong.service.RiderApplyService;
import com.shenkong.util.Result;
import com.shenkong.vo.RiderApplyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RiderApplyServiceImpl implements RiderApplyService {

    @Autowired
    private RiderApplyDao riderApplyDao;
    @Autowired
    private RiderDao riderDao;
    //查询提现列表
    @Override
    public Result<IPage<RiderApplyVO>> getRiderApplyList(Integer pageNum, Integer pageSize) {
        IPage<RiderApplyVO> page = new Page<>(pageNum, pageSize);
        IPage<RiderApplyVO> resultPage = riderApplyDao.selectRiderApplyList(page);

        if (resultPage.getRecords().isEmpty()) {
            return Result.success(resultPage);
        }
        return Result.success(resultPage);
    }
    //带姓名/手机号条件的提现列表查询
    @Override
    public Result<IPage<RiderApplyVO>> getRiderApplyListByCondition(String riderName, String tel, Integer pageNum, Integer pageSize) {
        // 分页参数默认值处理
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 10 : pageSize;

        // 条件参数去空格处理
        String riderNameTrim = (riderName == null) ? null : riderName.trim();
        String telTrim = (tel == null) ? null : tel.trim();
        riderNameTrim = riderNameTrim == "" ? null : riderNameTrim;
        telTrim = telTrim == "" ? null : telTrim;

        // 分页查询
        IPage<RiderApplyVO> page = new Page<>(pageNum, pageSize);
        IPage<RiderApplyVO> resultPage = riderApplyDao.selectRiderApplyListByCondition(page, riderNameTrim, telTrim);

        // 无匹配结果时的提示
        boolean hasCondition = (riderNameTrim != null) || (telTrim != null);
        if (hasCondition && resultPage.getRecords().isEmpty()) {
            return Result.error("暂无匹配的骑手提现申请记录");
        }
        return Result.success(resultPage);
    }
}
