package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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

    @Override
    public Result<Integer> deletePay(int id) {
        int i = this.payDao.deletePay(id);
        return Result.success(i);
    }

    @Override
    public Result<Integer> updatePay(Pay pay) {
        LambdaUpdateWrapper<Pay> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(pay.getPayName()!=null,Pay::getPayName,pay.getPayName())
                .set(pay.getTel()!=null,Pay::getTel,pay.getTel())
                .set(pay.getPaymentAccount()!=null,Pay::getPaymentAccount,pay.getPaymentAccount())
                .set(pay.getOpenName()!=null,Pay::getOpenName,pay.getOpenName())
                .set(pay.getPayTime()!=null,Pay::getPayTime,pay.getPayTime())
                .eq(Pay::getPayId,pay.getPayId());
        int update = this.payDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Result<IPage<Pay>> getByCondition(Pay pay) {
        Page<Pay> page = new Page<>();
        LambdaQueryWrapper<Pay> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(pay.getPayTime()!=null&&!pay.getPayTime().equals("0")){
            lambdaQueryWrapper.likeLeft(Pay::getPayTime,pay.getPayTime());
        }
        if (pay.getPaymentAccount()!=null&&!pay.getPaymentAccount().equals("")){
            lambdaQueryWrapper.like(Pay::getPaymentAccount,pay.getPaymentAccount());
        }
        if (pay.getPayName()!=null&&!pay.getPayName().equals("")){
            lambdaQueryWrapper.like(Pay::getPayName,pay.getPayName());
        }
        if (pay.getTel()!=null&&!pay.getTel().equals("")){
            lambdaQueryWrapper.like(Pay::getTel,pay.getTel());
        }
        lambdaQueryWrapper.eq(Pay::getDelflag,"0");
        Page<Pay> payPage = this.payDao.selectPage(page, lambdaQueryWrapper);
        return Result.success(payPage);
    }
}
