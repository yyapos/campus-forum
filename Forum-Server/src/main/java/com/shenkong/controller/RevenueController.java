package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.PayHistory;
import com.shenkong.service.RevenueService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2026/1/19  11:19
 * @Version: 1.0
 */
@RestController
@RequestMapping("/revenue")
public class RevenueController {

    @Autowired
    private RevenueService revenueService;
    @RequestMapping("/getTodayRevenue")
    public Result<Double> getTodayRevenue(@RequestParam Integer partnerId) {
        return  this.revenueService.getTodayRevenue(partnerId);
    }

    @RequestMapping("/getAllRevenue")
    public Result<Double> getAllRevenue(@RequestParam Integer partnerId) {
        return  this.revenueService.getAllRevenue(partnerId);
    }


    @RequestMapping("/getTodayStream")
    public Result<Double> getTodayStream(@RequestParam Integer partnerId) {
        return  this.revenueService.getTodayStream(partnerId);
    }

    @RequestMapping("/getAllStream")
    public Result<Double> getAllStream(@RequestParam Integer partnerId) {
        return  this.revenueService.getAllStream(partnerId);
    }

    @RequestMapping("/getTodayGet")
    public Result<Double> getTodayGet(@RequestParam Integer partnerId) {
        return  this.revenueService.getTodayGet(partnerId);
    }

    @RequestMapping("/getAllGet")
    public Result<IPage<PayHistory>> getAllGet(@RequestParam Integer partnerId,
                                               @RequestParam(defaultValue = "1") Integer pageNum,
                                               @RequestParam(defaultValue = "10") Integer pageSize) {
        return this.revenueService.getAllGet(partnerId,pageNum,pageSize);
    }

    @RequestMapping("/getRecent7DaysStream")
    public Result<List<Map<String, Object>>> getRecent7DaysStream(@RequestParam Integer partnerId) {
        return this.revenueService.getRecent7DaysStream(partnerId);
    }


    @RequestMapping("/getRecent30DaysStream")
    public Result<List<Map<String, Object>>> getRecent30DaysStream(@RequestParam Integer partnerId) {
        return this.revenueService.getRecent30DaysStream(partnerId);
    }
}
