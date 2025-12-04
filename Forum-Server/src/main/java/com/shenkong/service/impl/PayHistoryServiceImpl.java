package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.PayHistoryDao;
import com.shenkong.entity.Pay;
import com.shenkong.entity.PayHistory;
import com.shenkong.service.PayHistoryService;
import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import org.apache.coyote.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/3  14:53
 * @Version: 1.0
 */
@Service
public class PayHistoryServiceImpl implements PayHistoryService {

    @Autowired
    private PayHistoryDao payHistoryDao;

    @Override
    public HashMap<String,Object> payhistoryList(Integer pageNum, Integer pageSize) {
        int total = this.payHistoryDao.getTotal();
        HashMap<String,Object> map = new HashMap<>();
        map.put("total",total);

        List<PayHistory> payHistories = this.payHistoryDao.payhistoryList(pageNum, pageSize);
        map.put("list",payHistories);
        return map;

    }

    @Override
    public int addPayHistory(PayHistory payHistory) {
        return this.payHistoryDao.addPayHistory(payHistory);
    }

    @Override
    public Result<IPage<PayHistory>> getpayhistoryByCondition(PayHistory payHistory) {
        Page<PayHistory> page = new Page<>();
        LambdaQueryWrapper<PayHistory> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(payHistory.getPayTime()!=null&&!payHistory.getPayTime().equals("0")){
            lambdaQueryWrapper.likeLeft(PayHistory::getPayTime,payHistory.getPayTime());
        }
        if(payHistory.getReceivingAccount()!=null && !payHistory.getReceivingAccount().equals("")){
            lambdaQueryWrapper.like(PayHistory::getReceivingAccount,payHistory.getReceivingAccount());
        }

        if (payHistory.getPayName()!=null&&!payHistory.getPayName().equals("")){
            lambdaQueryWrapper.like(PayHistory::getPayName,payHistory.getPayName());
        }
        if (payHistory.getTel()!=null&&!payHistory.getTel().equals("")){
            lambdaQueryWrapper.like(PayHistory::getTel,payHistory.getTel());
        }
        Page<PayHistory> payPage = this.payHistoryDao.selectPage(page, lambdaQueryWrapper);
        return Result.success(payPage);
    }

}



