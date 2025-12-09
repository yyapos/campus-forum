package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.PayHistoryDao;
import com.shenkong.dto.PayHistoryDTO;
import com.shenkong.entity.Pay;
import com.shenkong.entity.PayHistory;
import com.shenkong.service.PayHistoryService;
import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import org.apache.coyote.Request;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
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

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private PayHistoryDao payHistoryDao;

    @Override
    public HashMap<String,Object> payhistoryList(Integer pageNum, Integer pageSize) {
        int total = this.payHistoryDao.getTotal();
        HashMap<String,Object> map = new HashMap<>();
        map.put("total",total);
        
        List<PayHistory> payHistories = this.payHistoryDao.payhistoryList(pageNum, pageSize);
        for (PayHistory payHistory : payHistories) {
            payHistory.setPaymentAccount(this.payHistoryDao.selectNameById(payHistory.getPayId()));
        }
        map.put("list",payHistories);
        return map;

    }

    @Override
    public int addPayHistory(PayHistory payHistory) {
        return this.payHistoryDao.addPayHistory(payHistory);
    }

    @Override
    public Result<IPage<PayHistory>> getpayhistoryByCondition(PayHistoryDTO payHistoryDTO) {
        Page<PayHistory> page = new Page<>(payHistoryDTO.getPageNum(),payHistoryDTO.getPageSize());

        LambdaQueryWrapper<PayHistory> lambdaQueryWrapper = new LambdaQueryWrapper<>();


        if (payHistoryDTO.getPayTime() != null) {
            String time = payHistoryDTO.getPayTime().format(DATE_FORMATTER);
            lambdaQueryWrapper.likeRight(PayHistory::getPayTime,time);
        }

        if (StringUtils.isNotEmpty(payHistoryDTO.getReceivingAccount())) {
            lambdaQueryWrapper.like(PayHistory::getReceivingAccount, payHistoryDTO.getReceivingAccount());
        }
        if (StringUtils.isNotEmpty(payHistoryDTO.getPayName())) {
            lambdaQueryWrapper.like(PayHistory::getPayName, payHistoryDTO.getPayName());
        }

        // 2. 分页查询基础数据
        Page<PayHistory> payPage = this.payHistoryDao.selectPage(page, lambdaQueryWrapper);

        // 3. 遍历结果，查询paymentAccount并赋值
        List<PayHistory> records = payPage.getRecords();
        if (CollectionUtils.isNotEmpty(records)) {
            records.forEach(payHistoryItem -> {
                // 3.1 获取payId，调用dao查询paymentAccount
                Integer payId = payHistoryItem.getPayId();
                if (payId != null) {
                    String paymentAccount = this.payHistoryDao.selectNameById(payId);
                    // 3.2 赋值到扩展字段
                    payHistoryItem.setPaymentAccount(paymentAccount);
                }
            });
        }

        // 4. 返回赋值后的分页结果
        return Result.success(payPage);
    }

}



