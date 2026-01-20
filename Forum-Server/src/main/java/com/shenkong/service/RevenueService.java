package com.shenkong.service;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2026/1/19  11:27
 * @Version: 1.0
 */

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.PayHistory;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface RevenueService {
    /**
     * 获取今日收入
     * @return 今日收入
     */
    Result<Double> getTodayRevenue(Integer partnerId);

     /**
     * 获取所有收入
     * @return 所有收入
     */
    Result<Double> getAllRevenue(Integer partnerId);



     /**
     * 获取今日流量
     * @return 今日流量
     */
    Result<Double> getTodayStream(Integer partnerId);

     /**
     * 获取所有流量
     * @return 所有流量
     */
    Result<Double> getAllStream(Integer partnerId);

     /**
     * 获取今日获取量
     * @return 今日获取量
     */
    Result<Double> getTodayGet(Integer partnerId);

     /**
     * 获取所有获取量
     * @return 所有获取量
     */
     Result<IPage<PayHistory>> getAllGet(Integer partnerId, Integer pageNum, Integer pageSize);

    // 新增：获取近7日每日流水
    Result<List<Map<String, Object>>> getRecent7DaysStream(Integer partnerId);

    // 新增：获取近30日每日流水
    Result<List<Map<String, Object>>> getRecent30DaysStream(Integer partnerId);

}
