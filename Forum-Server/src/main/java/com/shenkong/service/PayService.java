package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.PayDTO;
import com.shenkong.entity.Pay;
import com.shenkong.entity.PayHistory;
import com.shenkong.util.Result;
import com.shenkong.vo.MerchantTodayVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/2  11:18
 * @Version: 1.0
 */
@Service
public interface PayService {
    Result<Integer> insertPay(Pay pay);

    Result<IPage<Pay>> getAllPay(int pageNum, int pageSize);

    Result<Integer> deletePay(int id);

    Result<Integer> updatePay(Pay pay);

//    Result<IPage<Pay>> getByCondition(Pay pay);

    Result<IPage<Pay>> getByCondition(PayDTO payDTO);

    Result<Pay> getPayById(int id);

     /**
      * 商家打款
      * @param id
      * @return
      */

     /**
      * 商家查询自己的今日收款记录
      * @param id
      * @return
      */
    Result<Double> merchantTodayPay(Integer id);

     /**
      * 商家查询自己收款金额
      * @param id
      * @return
      */
    Result<Double> merchantAll(Integer id);


    Result<IPage<List<PayHistory>>> merchantPay(Integer id, int pageNum, int pageSize);
}
