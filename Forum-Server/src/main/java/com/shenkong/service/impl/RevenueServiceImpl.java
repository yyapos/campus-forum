package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.PayHistoryDao;
import com.shenkong.dao.RevenueDao;
import com.shenkong.entity.Order;
import com.shenkong.entity.PayHistory;
import com.shenkong.service.RevenueService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2026/1/19  11:27
 * @Version: 1.0
 */
@Service
public class RevenueServiceImpl implements RevenueService {

    @Autowired

    private RevenueDao revenueDao;
    @Autowired
    private PayHistoryDao payHistoryDao;

    @Override
    public Result<Double> getTodayRevenue(Integer partnerId) {
        double todayRevenue = 0.00;
        List<Order> orders = null;
        LocalDate today = LocalDate.now();
        List<Integer> merchantIds = this.revenueDao.getMerchantIdByPartnerId(partnerId);
        System.out.println(merchantIds);
        if (merchantIds != null && !merchantIds.isEmpty()) {
            for (Integer merchantId : merchantIds) {
                LambdaQueryWrapper<Order> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(Order::getOrderStatus, 4)
                        .eq(Order::getMerchantId, merchantId)
                        .like(Order::getOrderTime, today.toString());
                orders = this.revenueDao.selectList(lambdaQueryWrapper);
                for (Order order : orders) {
                    System.out.println(todayRevenue
                    );
                    todayRevenue += order.getPartnerProfit().doubleValue();
                }
            }

        }

        return Result.success(todayRevenue);
    }


    @Override
    public Result<Double> getAllRevenue(Integer partnerId) {
        double todayRevenue = 0.00;
        List<Order> orders = null;
        List<Integer> merchantIds = this.revenueDao.getMerchantIdByPartnerId(partnerId);
        System.out.println(merchantIds);
        if (merchantIds != null && !merchantIds.isEmpty()) {
            for (Integer merchantId : merchantIds) {
                LambdaQueryWrapper<Order> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(Order::getOrderStatus, 4)
                        .eq(Order::getMerchantId, merchantId);
                orders = this.revenueDao.selectList(lambdaQueryWrapper);
                for (Order order : orders) {
                    System.out.println(todayRevenue
                    );
                    todayRevenue += order.getPartnerProfit().doubleValue();
                }
            }

        }

        return Result.success(todayRevenue);
    }


    @Override
    public Result<Double> getTodayStream(Integer partnerId) {
        double todayStream = 0.00;
        List<Order> orders = null;
        LocalDate today = LocalDate.now();
        List<Integer> merchantIds = this.revenueDao.getMerchantIdByPartnerId(partnerId);
        System.out.println(merchantIds);
        if (merchantIds != null && !merchantIds.isEmpty()) {
            for (Integer merchantId : merchantIds) {
                LambdaQueryWrapper<Order> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(Order::getOrderStatus, 4)
                        .eq(Order::getMerchantId, merchantId)
                        .like(Order::getOrderTime, today.toString());
                orders = this.revenueDao.selectList(lambdaQueryWrapper);
                for (Order order : orders) {
                    System.out.println(todayStream
                    );
                    todayStream += order.getPartnerProfit().doubleValue();
                }
            }
        }
        String s = today.toString();
        String payAccount = this.revenueDao.getAccountByPartnerId(partnerId);
        List<PayHistory> lists = this.revenueDao.getHistoryByPayAccount(payAccount, s);
        for (PayHistory list : lists) {
            todayStream += Double.parseDouble(list.getPayMoney());
        }
        return Result.success(todayStream);
    }


    @Override
    public Result<Double> getAllStream(Integer partnerId) {
        double todayStream = 0.00;
        List<Order> orders = null;
        List<Integer> merchantIds = this.revenueDao.getMerchantIdByPartnerId(partnerId);
        System.out.println(merchantIds);
        if (merchantIds != null && !merchantIds.isEmpty()) {
            for (Integer merchantId : merchantIds) {
                LambdaQueryWrapper<Order> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                lambdaQueryWrapper.eq(Order::getOrderStatus, 4)
                        .eq(Order::getMerchantId, merchantId);
                orders = this.revenueDao.selectList(lambdaQueryWrapper);
                for (Order order : orders) {
                    System.out.println(todayStream
                    );
                    todayStream += order.getPartnerProfit().doubleValue();
                }
            }
        }

        String payAccount = this.revenueDao.getAccountByPartnerId(partnerId);
        List<PayHistory> lists = this.revenueDao.getHistoryByPayAccountAll(payAccount);
        for (PayHistory list : lists) {
            todayStream += Double.parseDouble(list.getPayMoney());
        }
        return Result.success(todayStream);
    }

    @Override
    public Result<Double> getTodayGet(Integer partnerId) {
        double todayGet = 0.00;
        LocalDate today = LocalDate.now();
        String payAccount = this.revenueDao.getAccountByPartnerId(partnerId);
        List<PayHistory> lists = this.revenueDao.getHistoryByPayAccount(payAccount, today.toString());
        for (PayHistory list : lists) {
            todayGet += Double.parseDouble(list.getPayMoney());
        }
        return Result.success(todayGet);
    }


        @Override
    public Result<IPage<PayHistory>> getAllGet(Integer partnerId, Integer pageNum, Integer pageSize) {
        IPage<PayHistory> page = new Page<>(pageNum, pageSize);
        String payAccount = this.revenueDao.getAccountByPartnerId(partnerId);
        LambdaQueryWrapper<PayHistory> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(PayHistory::getReceivingAccount,payAccount);
        List<PayHistory> lists = this.payHistoryDao.selectList(lambdaQueryWrapper);
        page.setRecords(lists);
        return Result.success(page);
    }


    @Override
    public Result<List<Map<String, Object>>> getRecent7DaysStream(Integer partnerId) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 循环获取近7天（含今日）
        for (int i = 6; i >= 0; i--) {
            LocalDate currentDate = today.minusDays(i);
            String dateStr = currentDate.toString();
            double dayStream = 0.00;

            // 1. 查询当天订单的partnerProfit（复用之前的逻辑）
            List<Integer> merchantIds = this.revenueDao.getMerchantIdByPartnerId(partnerId);
            if (merchantIds != null && !merchantIds.isEmpty()) {
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getOrderStatus, 4)
                        .in(Order::getMerchantId, merchantIds)
                        .like(Order::getOrderTime, dateStr);
                List<Order> orders = this.revenueDao.selectList(orderWrapper);
                for (Order order : orders) {
                    dayStream += order.getPartnerProfit().doubleValue();
                }
            }

            // 2. 查询当天PayHistory的payMoney（复用之前的逻辑）
            String payAccount = this.revenueDao.getAccountByPartnerId(partnerId);
            List<PayHistory> payHistories = this.revenueDao.getHistoryByPayAccount(payAccount, dateStr);
            for (PayHistory ph : payHistories) {
                dayStream += Double.parseDouble(ph.getPayMoney());
            }

            // 封装“日期-金额”到Map
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", dateStr.substring(5)); // 取“月.日”格式，比如“1.1”
            dayData.put("amount", dayStream);
            resultList.add(dayData);
        }
        return Result.success(resultList);
    }


    @Override
    public Result<List<Map<String, Object>>> getRecent30DaysStream(Integer partnerId) {
        List<Map<String, Object>> resultList = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 循环获取近30天（含今日）：i从29到0，对应30天前到今天
        for (int i = 29; i >= 0; i--) {
            LocalDate currentDate = today.minusDays(i);
            String dateStr = currentDate.toString();
            double dayStream = 0.00;

            // 1. 查询当天订单的partnerProfit（批量查询，避免N+1）
            List<Integer> merchantIds = this.revenueDao.getMerchantIdByPartnerId(partnerId);
            if (merchantIds != null && !merchantIds.isEmpty()) {
                LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
                orderWrapper.eq(Order::getOrderStatus, 4)
                        .in(Order::getMerchantId, merchantIds)
                        .like(Order::getOrderTime, dateStr);
                List<Order> orders = this.revenueDao.selectList(orderWrapper);
                for (Order order : orders) {
                    dayStream += order.getPartnerProfit().doubleValue();
                }
            }

            // 2. 查询当天PayHistory的payMoney
            String payAccount = this.revenueDao.getAccountByPartnerId(partnerId);
            List<PayHistory> payHistories = this.revenueDao.getHistoryByPayAccount(payAccount, dateStr);
            for (PayHistory ph : payHistories) {
                dayStream += Double.parseDouble(ph.getPayMoney());
            }

            // 封装“日期-金额”：30天建议保留完整日期（如2026-01-01），避免月份混淆
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", dateStr); // 完整日期格式：yyyy-MM-dd
            dayData.put("amount", dayStream);
            resultList.add(dayData);
        }
        return Result.success(resultList);
    }



}
