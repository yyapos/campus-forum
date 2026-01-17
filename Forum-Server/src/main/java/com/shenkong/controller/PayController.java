package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.PayDTO;
import com.shenkong.entity.Pay;
import com.shenkong.entity.PayHistory;
import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import com.shenkong.vo.MerchantTodayVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/2  11:17
 * @Version: 1.0
 */
@RestController
@RequestMapping("/pay")
public class PayController {
    @Autowired
    private PayService payService;

    @RequestMapping("/insertPay")
    public Result<Integer> insertPay(@RequestBody Pay pay) {
        return this.payService.insertPay(pay);
    }

    @RequestMapping("/getAllPay")
    public Result<IPage<Pay>> getAllPay(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return this.payService.getAllPay(pageNum, pageSize);
    }

    @RequestMapping("/deletePay")
    public Result<Integer> deletePay(@RequestParam int id) {
        return this.payService.deletePay(id);
    }

    @RequestMapping("/updatePay")
    public Result<Integer> updatePay(@RequestBody Pay pay) {
        return this.payService.updatePay(pay);
    }

    @RequestMapping("/getByCondition")
    public Result<IPage<Pay>> getByCondition(@RequestBody PayDTO payDTO) {
        if (payDTO.getPageNum() == null) {
            payDTO.setPageNum(1);
        }
        if (payDTO.getPageSize() == null) {
            payDTO.setPageSize(10);
        }
        return this.payService.getByCondition(payDTO);

    }

    @RequestMapping("/getPayById")
    public Result<Pay> getPayById(@RequestParam int id) {
        return this.payService.getPayById(id);
    }


    /**
     * 商家打款
     * @param
     * @return
     */
    @RequestMapping("/merchantPay")
    public Result<IPage<List<PayHistory>>> merchantPay(
            @RequestParam Integer id,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return this.payService.merchantPay(id, pageNum, pageSize);
    }

    /**
     * 商家查询自己的今日收款记录
     * @param id
     * @return
     */
    @RequestMapping("/merchantTodayPay")
    public Result<Double> merchantTodayPay(@RequestParam Integer id) {
        return this.payService.merchantTodayPay(id);
    }

    /**
     * 商家查询自己收款金额
     * @param id
     * @return
     */
    @RequestMapping("/merchantPayAll")
    public Result<Double> merchantPayList(@RequestParam Integer id) {
        return this.payService.merchantAll(id);
    }
}
