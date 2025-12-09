package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PayDTO;
import com.shenkong.entity.Pay;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/2  11:18
 * @Version: 1.0
 */
@Service
public interface PayService {
    Result<Integer> insertPay(Pay pay);

    Result<IPage<Pay>> getAllPay(int pageNum,int pageSize);

    Result<Integer> deletePay(int id);

    Result<Integer> updatePay(Pay pay);

//    Result<IPage<Pay>> getByCondition(Pay pay);

    Result<IPage<Pay>> getByCondition(PayDTO payDTO

    );
}
