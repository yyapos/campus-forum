package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PayDTO;
import com.shenkong.entity.Pay;
import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    public Result<Integer> insertPay(@RequestBody Pay pay){
        return this.payService.insertPay(pay);
    }

    @RequestMapping("/getAllPay")
    public Result<IPage<Pay>> getAllPay(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ){
        return this.payService.getAllPay(pageNum,pageSize);
    }

    @RequestMapping("/deletePay")
    public Result<Integer> deletePay(@RequestParam int id){
        return this.payService.deletePay(id);
    }

    @RequestMapping("/updatePay")
    public Result<Integer> updatePay(@RequestBody Pay pay){
        return this.payService.updatePay(pay);
    }

    @RequestMapping("/getByCondition")
    public Result<IPage<Pay>> getByCondition(@RequestBody PayDTO payDTO){
        if (payDTO.getPageNum() == null) {
            payDTO.setPageNum(1);
        }
        if (payDTO.getPageSize() == null) {
            payDTO.setPageSize(10);
        }
        return this.payService.getByCondition(payDTO);

    }

    @RequestMapping("/getPayById")
    public Result<Pay> getPayById(@RequestParam int id){
        return this.payService.getPayById(id);
    }
}
