package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.PayHistoryDTO;
import com.shenkong.entity.PayHistory;
import com.shenkong.service.PayHistoryService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/3  14:54
 * @Version: 1.0
 */
@RestController
@RequestMapping("/payhistory")
public class PayHistoryController {

    @Autowired
    private PayHistoryService payHistoryService;

    @RequestMapping("/payhistoryList")
    public Result<HashMap<String,Object>> payhistoryList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ){
        HashMap<String, Object> stringObjectHashMap = this.payHistoryService.payhistoryList(pageNum, pageSize);
        return Result.success(stringObjectHashMap);
    }
    @RequestMapping("/addPayHistory")
    public Result<Integer> addPayHistory(@RequestBody PayHistory payHistory){
        int i = this.payHistoryService.addPayHistory(payHistory);
        return Result.success(i);
    }

    @RequestMapping("/getpayhistoryByCondition")
    public Result<IPage<PayHistory>> getpayhistoryByCondition(@RequestBody PayHistoryDTO payHistoryDTO){
        return this.payHistoryService.getpayhistoryByCondition(payHistoryDTO);
    }
}




