package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dao.PayDao;
import com.shenkong.entity.Pay;
import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/2  11:18
 * @Version: 1.0
 */
@Service
public class PayServiceImpl implements PayService {
    @Autowired
    private PayDao payDao;
    @Override
    public Result<Integer> insertPay(Pay pay) {
        int insert = this.payDao.insert(pay);
        return Result.success(insert);
    }

    @Override
    public Result<IPage<Pay>> getAllPay(int pageNum, int pageSize) {
        Page<Pay> page = new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<Pay> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Pay::getDelflag,"0");
        Page<Pay> payPage = this.payDao.selectPage(page, lambdaQueryWrapper);
        return Result.success(payPage);
    }
}
