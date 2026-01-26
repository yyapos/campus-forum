package com.shenkong.controller;

import com.shenkong.service.MerchanttotalService;
import com.shenkong.util.Result; // 引入 Result 类
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/merchanttotal")
public class MerchantdailytotalController {

    @Autowired
    private MerchanttotalService merchanttotalService;

    /**
     * 月统计：可选传month，不传则查所有月份；传则查指定月份
     * 示例1：/merchanttotal/month → 查所有商家所有月份流水
     * 示例2：/merchanttotal/month?month=2025-12 → 查2025-12所有商家流水
     * 示例3：/merchanttotal/month?month=2025-12&merchantName=商家 → 查2025-12名称含“商家”的所有商家流水
     */
    @GetMapping("/month")
    public Result<Map<String, Object>> getMonthTotalList(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) String merchantName,
            @RequestParam(required = false,defaultValue = "1") Integer pageNum,
            @RequestParam(required = false,defaultValue = "10") Integer pageSize) {
        Map<String, Object> param = new HashMap<>();
        param.put("month", month);
        param.put("merchantName", merchantName);
        param.put("pageNum", pageNum);
        param.put("pageSize", pageSize);

        return merchanttotalService.getMonthTotalList(param);
    }

    /**
     * 日详情：传month+merchantId（必填），查该商家当月每日数据
     * 【新增】可选传 statDate (yyyy-MM-dd)，查询单日数据。
     * 示例：/merchanttotal/day?month=2025-12&merchantId=2 → 查商家2 2025-12每日数据列表
     * 示例：/merchanttotal/day?month=2025-12&merchantId=2&statDate=2025-12-15 → 查商家2 2025-12-15单日数据
     */
    @GetMapping("/day")
    public Result<Map<String, Object>> getDayDetailList(
            @RequestParam(required = false) String month,
            @RequestParam Integer merchantId,
            @RequestParam(required = false) String statDate, // 新增的 statDate 参数
            @RequestParam(required = false,defaultValue = "1") Integer pageNum,
            @RequestParam(required = false,defaultValue = "10") Integer pageSize) {

        // 基础参数校验
        if (merchantId == null || merchantId <= 0) {
            return Result.error("merchantId必须是大于0的有效数字");
        }

        Map<String, Object> param = new HashMap<>();
        param.put("month", month);
        param.put("merchantId", merchantId);
        param.put("statDate", statDate); // 传递 statDate 参数
        param.put("pageNum", pageNum);
        param.put("pageSize", pageSize);

        return merchanttotalService.getDayDetailList(param);
    }

    /**
     * 年统计：根据商家 ID 查询该商家历年的数据汇总（不分页，用于柱状图）
     * 示例：/merchanttotal/year?merchantId=3
     */
    @GetMapping("/year")
    public Result<List<Map<String, Object>>> getYearTotalList(
            @RequestParam Integer merchantId) {
        Map<String, Object> param = new HashMap<>();
        param.put("merchantId", merchantId);

        return merchanttotalService.getYearTotalList(param);
    }

    /**
     * 商家流水统计图：查询当年该商家所有月份的流水趋势（1-12月完整数据）
     * 示例：/merchanttotal/trend?year=2025&merchantId=3
     */
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getMerchantMonthlyTrend(
            @RequestParam(required = false) String year,
            @RequestParam Integer merchantId) {
        Map<String, Object> param = new HashMap<>();
        param.put("year", year);
        param.put("merchantId", merchantId);
        return merchanttotalService.getMerchantMonthlyTrend(param);
    }



    /**
     * 获取统计看板核心数据（蓝色区域）
     */
    @GetMapping("/header")
    public Result<Map<String, Object>> getHeaderStats(@RequestParam Integer merchantId) {
        return merchanttotalService.getMerchantHeaderStats(merchantId);
    }

    /**
     * 获取近7天/30天经营趋势
     * @param days 传入 7 或 30
     */
    @GetMapping("/days")
    public Result<List<Map<String, Object>>> getRecentTrend(
            @RequestParam Integer merchantId,
            @RequestParam(defaultValue = "7") Integer days) {
        return merchanttotalService.getRecentDaysTrend(merchantId, days);
    }

    /**
     * 商家看板：查询历史总流水和总订单数
     * GET /merchant/total/overview?merchantId=1
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview(@RequestParam Integer merchantId) {
        return merchanttotalService.getMerchantTotalOverview(merchantId);
    }

    /**
     * 商家年度统计：获取近5年每一年的总流水和总订单
     * GET /merchant/total/five-year?merchantId=1
     */
    @GetMapping("/years")
    public Result<List<Map<String, Object>>> getFiveYearStats(@RequestParam Integer merchantId) {
        return merchanttotalService.getFiveYearStats(merchantId);
    }

    /**
     * 获取商家经营趋势（仅限纯收益统计）
     * 对应原型图中的“近7日”或“近30日”按钮切换逻辑
     * * @param merchantId 商家ID
     * @param days 统计天数（默认7天，可传30）
     * @return 包含日期(statDate)和纯收益(pureProfit)的列表
     */
    @GetMapping("/profitTrend")
    public Result<List<Map<String, Object>>> getMerchantProfitTrend(
            @RequestParam Integer merchantId,
            @RequestParam(defaultValue = "7") Integer days) {

        // 1. 安全过滤：限制最大查询范围，防止因天数过多导致循环查询影响性能
        int safeDays = (days > 90) ? 90 : days;

        // 2. 调用服务层逻辑
        return merchanttotalService.getRecentMerchantProfitTrend(merchantId, safeDays);
    }

}