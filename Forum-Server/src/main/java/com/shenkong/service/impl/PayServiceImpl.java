package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dao.PayDao;
import com.shenkong.dto.PayDTO;
import com.shenkong.entity.Pay;
import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/2  11:18
 * @Version: 1.0
 */
@Service
public class PayServiceImpl implements PayService {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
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
    public Result<IPage<Pay>> getByCondition(PayDTO payDTO) {
        Page<Pay> page = new Page<>(
                payDTO.getPageNum(),payDTO.getPageSize()
        );
        LambdaQueryWrapper<Pay> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(payDTO.getPayTime()!=null){
            String time = payDTO.getPayTime().format(DATE_FORMATTER);
            lambdaQueryWrapper.likeRight(Pay::getPayTime,time);
        }
        if (payDTO.getPaymentAccount()!=null&&!payDTO.getPaymentAccount().equals("")){
            lambdaQueryWrapper.like(Pay::getPaymentAccount,payDTO.getPaymentAccount());
        }
        if (payDTO.getPayName()!=null&&!payDTO.getPayName().equals("")){
            lambdaQueryWrapper.like(Pay::getPayName,payDTO.getPayName());
        }
        lambdaQueryWrapper.eq(Pay::getDelflag,"0");
        Page<Pay> payPage = this.payDao.selectPage(page, lambdaQueryWrapper);
        return Result.success(payPage);
    }

    @Override
    public Result<Pay> getPayById(int id) {
        Pay pay = this.payDao.selectPayById(id);
        return Result.success(pay);
    }
}
