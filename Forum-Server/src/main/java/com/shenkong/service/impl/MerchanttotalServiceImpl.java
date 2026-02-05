package com.shenkong.service.impl;

import com.shenkong.dao.MerchanttotalDao;
import com.shenkong.dto.MerchantMonthiltotalDTO;
import com.shenkong.dto.MerchantYeartotalDTO;
import com.shenkong.dto.MerchantdailytotalDTO;
import com.shenkong.service.MerchanttotalService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class MerchanttotalServiceImpl implements MerchanttotalService {

    @Autowired
    private MerchanttotalDao merchanttotalDao;

    // 日期格式化器：statDate（yyyy-MM-dd）、operationTime（yyyy-MM-dd HH:mm:ss）
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 分页参数处理工具方法
    private void handlePageParam(Map<String, Object> param) {
        Integer pageNum = (Integer) Objects.requireNonNullElse(param.get("pageNum"), 1);
        Integer pageSize = (Integer) Objects.requireNonNullElse(param.get("pageSize"), 10);

        pageNum = pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize < 1 ? 10 : pageSize;
        param.put("pageNum", pageNum);
        param.put("pageSize", pageSize);
        param.put("offset", (pageNum - 1) * pageSize); // 计算偏移量
    }

    /**
     * 月统计：兼容不传month查所有月份，传则查指定月份
     */
    @Override
    public Result<Map<String, Object>> getMonthTotalList(Map<String, Object> queryParam) {
        handlePageParam(queryParam);

        // 自动补全 year 参数以支持 XML 中的时间轴 CTE 生成
        String month = (String) queryParam.get("month");
        String year = (String) queryParam.get("year");
        if (month != null && !month.trim().isEmpty()) {
            if (year == null || year.trim().isEmpty()) {
                queryParam.put("year", month.substring(0, 4));
            }
        } else {
            if (year == null || year.trim().isEmpty()) {
                queryParam.put("year", String.valueOf(LocalDate.now().getYear()));
            }
        }

        Integer pageNum = (Integer) queryParam.get("pageNum");
        Integer pageSize = (Integer) queryParam.get("pageSize");

        List<MerchantMonthiltotalDTO> list = merchanttotalDao.selectMonthTotalList(queryParam);
        Long total = merchanttotalDao.selectMonthTotalCount(queryParam);
        Integer pages = total == 0 ? 0 : (int) Math.ceil((double) total / pageSize);

        // 格式化操作时间
        String formattedOperationTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        List<Map<String, Object>> formattedList = new ArrayList<>();
        for (MerchantMonthiltotalDTO dto : list) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("merchantId", dto.getMerchantId());
            itemMap.put("merchantName", dto.getMerchantName());
            // 确保month字段不为空（取自订单的月份分组）
            itemMap.put("month", dto.getMonth());
            itemMap.put("dealAmount", dto.getDealAmount());
            itemMap.put("orderCount", dto.getOrderCount());
            itemMap.put("paymentAmount", dto.getPaymentAmount());
            itemMap.put("flowAmount", dto.getFlowAmount());
            itemMap.put("operationTime", formattedOperationTime);
            formattedList.add(itemMap);
        }

        Map<String, Object> resultData = new HashMap<>();
        resultData.put("total", total);
        resultData.put("pages", pages);
        resultData.put("list", formattedList);
        resultData.put("pageNum", pageNum);
        resultData.put("pageSize", pageSize);

        return Result.success(resultData);
    }

    /**
     * 日详情：查指定商家+指定月份/日期的每日数据
     */
    @Override
    public Result<Map<String, Object>> getDayDetailList(Map<String, Object> queryParam) {
        // 校验商家有效性
        Integer merchantId = (Integer) queryParam.get("merchantId");
        if (merchantId == null || merchantId <= 0 || !merchanttotalDao.checkMerchantValid(merchantId)) {
            // 使用 Result.error(String msg) 封装错误
            return Result.error("该商家不存在或未审核通过/已删除");
        }

        handlePageParam(queryParam);
        Integer pageNum = (Integer) queryParam.get("pageNum");
        Integer pageSize = (Integer) queryParam.get("pageSize");

        // DAO 层将根据 queryParam 中的 month 和新增的 statDate 进行过滤
        List<MerchantdailytotalDTO> list = merchanttotalDao.selectDayDetailList(queryParam);
        Long total = merchanttotalDao.selectDayDetailCount(queryParam);
        Integer pages = total == 0 ? 0 : (int) Math.ceil((double) total / pageSize);

        // 格式化日期
        String formattedOperationTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        List<Map<String, Object>> formattedList = new ArrayList<>();
        for (MerchantdailytotalDTO dto : list) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("statDate", dto.getStatDate() != null ? dto.getStatDate().format(DATE_FORMATTER) : null);
            itemMap.put("merchantId", dto.getMerchantId());
            itemMap.put("merchantName", dto.getMerchantName());
            itemMap.put("dealAmount", dto.getDealAmount());
            itemMap.put("orderCount", dto.getOrderCount());
            itemMap.put("paymentAmount", dto.getPaymentAmount());
            itemMap.put("flowAmount", dto.getFlowAmount());
            itemMap.put("operationTime", formattedOperationTime);
            formattedList.add(itemMap);
        }

        Map<String, Object> resultData = new HashMap<>();
        resultData.put("total", total);
        resultData.put("pages", pages);
        resultData.put("list", formattedList);
        resultData.put("pageNum", pageNum);
        resultData.put("pageSize", pageSize);

        return Result.success(resultData);
    }

    /**
     * 年统计：查询指定商家历年的数据汇总
     */
    @Override
    public Result<List<Map<String, Object>>> getYearTotalList(Map<String, Object> queryParam) {
        // 校验商家 ID
        Integer merchantId = (Integer) queryParam.get("merchantId");
        if (merchantId == null || !merchanttotalDao.checkMerchantValid(merchantId)) {
            return Result.error("请指定有效的商家ID以查询历年汇总数据");
        }

        // 直接获取完整列表
        List<MerchantYeartotalDTO> list = merchanttotalDao.selectYearTotalList(queryParam);

        // 格式化数据和操作时间
        String formattedOperationTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        List<Map<String, Object>> formattedList = new ArrayList<>();
        for (MerchantYeartotalDTO dto : list) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("merchantId", dto.getMerchantId());
            itemMap.put("merchantName", dto.getMerchantName());
            itemMap.put("year", dto.getYear());
            itemMap.put("dealAmount", dto.getDealAmount());
            itemMap.put("orderCount", dto.getOrderCount());
            itemMap.put("paymentAmount", dto.getPaymentAmount());
            itemMap.put("flowAmount", dto.getFlowAmount());
            itemMap.put("operationTime", formattedOperationTime);
            formattedList.add(itemMap);
        }

        // 直接返回列表数据
        return Result.success(formattedList);
    }

    /**
     * 商家月度趋势统计（用于统计图）
     */
    @Override
    public Result<List<Map<String, Object>>> getMerchantMonthlyTrend(Map<String, Object> queryParam) {
        Integer merchantId = (Integer) queryParam.get("merchantId");
        if (merchantId == null || merchantId <= 0 || !merchanttotalDao.checkMerchantValid(merchantId)) {
            return Result.error("商家信息无效或不存在");
        }

        // 补全年份参数支持趋势图时间轴
        String year = (String) queryParam.get("year");
        if (year == null || year.trim().isEmpty()) {
            queryParam.put("year", String.valueOf(LocalDate.now().getYear()));
        }

        List<MerchantMonthiltotalDTO> list = merchanttotalDao.selectMerchantMonthlyTrend(queryParam);

        // 格式化数据和操作时间
        String formattedOperationTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        List<Map<String, Object>> formattedList = new ArrayList<>();
        for (MerchantMonthiltotalDTO dto : list) {
            Map<String, Object> itemMap = new HashMap<>();
            itemMap.put("merchantId", dto.getMerchantId());
            itemMap.put("merchantName", dto.getMerchantName());
            itemMap.put("month", dto.getMonth());
            itemMap.put("dealAmount", dto.getDealAmount());
            itemMap.put("orderCount", dto.getOrderCount());
            itemMap.put("paymentAmount", dto.getPaymentAmount());
            itemMap.put("flowAmount", dto.getFlowAmount());
            itemMap.put("operationTime", formattedOperationTime);
            formattedList.add(itemMap);
        }

        return Result.success(formattedList);
    }


    /**
     * 商家头部数据统计
     */
    @Override
    public Result<Map<String, Object>> getMerchantHeaderStats(Integer merchantId) {
        if (merchantId == null || !merchanttotalDao.checkMerchantValid(merchantId)) {
            return Result.error("无效的商家ID");
        }

        // --- 1. 获取今日收益 (严格限制今日日期) ---
        Map<String, Object> todayParam = new HashMap<>();
        todayParam.put("merchantId", merchantId);
        todayParam.put("statDate", LocalDate.now().toString());
        todayParam.put("offset", 0);
        todayParam.put("pageSize", 1);

        List<MerchantdailytotalDTO> todayList = merchanttotalDao.selectDayDetailList(todayParam);
        BigDecimal todayEarnings = BigDecimal.ZERO;
        if (!todayList.isEmpty()) {
            // 取 SQL 已经计算好的 flowAmount (订单收益 + 打款)
            todayEarnings = todayList.get(0).getFlowAmount();
        }

        // --- 2. 获取累计总收益 (不传 statDate 以扫描全表) ---
        Map<String, Object> totalParam = new HashMap<>();
        totalParam.put("merchantId", merchantId);

        List<MerchantYeartotalDTO> yearList = merchanttotalDao.selectYearTotalList(totalParam);
        BigDecimal totalEarnings = yearList.stream()
                .map(dto -> dto.getFlowAmount() != null ? dto.getFlowAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // --- 3. 封装返回结果 ---
        Map<String, Object> result = new HashMap<>();
        result.put("todayEarnings", todayEarnings.setScale(2, RoundingMode.HALF_UP));
        result.put("totalEarnings", totalEarnings.setScale(2, RoundingMode.HALF_UP));

        return Result.success(result);
    }

    /**
     * 最近 N 天的趋势统计
     */
    @Override
    public Result<List<Map<String, Object>>> getRecentDaysTrend(Integer merchantId, Integer days) {
        if (merchantId == null || !merchanttotalDao.checkMerchantValid(merchantId)) {
            return Result.error("商家信息无效");
        }

        List<Map<String, Object>> trendList = new ArrayList<>();
        LocalDate today = LocalDate.now();
        String formattedOperationTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);

        // 循环倒推日期，补全无数据日期的 0
        for (int i = days - 1; i >= 0; i--) {
            LocalDate targetDate = today.minusDays(i);
            String dateStr = targetDate.format(DATE_FORMATTER);

            Map<String, Object> query = new HashMap<>();
            query.put("merchantId", merchantId);
            query.put("statDate", dateStr);
            query.put("offset", 0);
            query.put("pageSize", 1);

            List<MerchantdailytotalDTO> dayData = merchanttotalDao.selectDayDetailList(query);
            Map<String, Object> item = new HashMap<>();
            item.put("statDate", dateStr);

            if (dayData != null && !dayData.isEmpty()) {
                MerchantdailytotalDTO dto = dayData.get(0);
                item.put("flowAmount", dto.getFlowAmount());
                item.put("orderCount", dto.getOrderCount());
            } else {
                item.put("flowAmount", BigDecimal.ZERO.setScale(2));
                item.put("orderCount", 0);
            }
            item.put("operationTime", formattedOperationTime);
            trendList.add(item);
        }
        return Result.success(trendList);
    }

    /**
     * 商家总览统计
     */
    @Override
    public Result<Map<String, Object>> getMerchantTotalOverview(Integer merchantId) {
        // 1. 校验商家
        if (merchantId == null || !merchanttotalDao.checkMerchantValid(merchantId)) {
            return Result.error("无效的商家ID");
        }

        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("merchantId", merchantId);

        // 2. 调用你原有的年统计接口 (该接口返回的是每一年的统计列表)
        List<MerchantYeartotalDTO> yearList = merchanttotalDao.selectYearTotalList(queryParam);

        // 3. 累加所有年份的数据得到“总计”
        BigDecimal totalFlowAmount = BigDecimal.ZERO;
        Integer totalOrderCount = 0;

        if (yearList != null && !yearList.isEmpty()) {
            for (MerchantYeartotalDTO yearDto : yearList) {
                // 累加总流水 (flowAmount 在你原有的 SQL 中代表成交总额)
                if (yearDto.getFlowAmount() != null) {
                    totalFlowAmount = totalFlowAmount.add(yearDto.getFlowAmount());
                }
                // 累积总订单数
                if (yearDto.getOrderCount() != null) {
                    totalOrderCount += yearDto.getOrderCount();
                }
            }
        }

        // 4. 封装结果
        Map<String, Object> result = new HashMap<>();
        // 总流水，保留两位小数
        result.put("totalFlowAmount", totalFlowAmount.setScale(2, RoundingMode.HALF_UP));
        // 总订单数
        result.put("totalOrderCount", totalOrderCount);

        return Result.success(result);
    }
    // 获取商家五年统计数据
    @Override
    public Result<List<Map<String, Object>>> getFiveYearStats(Integer merchantId) {
        if (merchantId == null || !merchanttotalDao.checkMerchantValid(merchantId)) {
            return Result.error("无效的商家ID");
        }

        // 1. 获取数据库中该商家的所有年度统计数据
        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("merchantId", merchantId);
        List<MerchantYeartotalDTO> yearDataList = merchanttotalDao.selectYearTotalList(queryParam);

        // 将数据库结果转为 Map 方便匹配查询，Key 为年份字符串（如 "2026"）
        Map<String, MerchantYeartotalDTO> dataMap = new HashMap<>();
        if (yearDataList != null) {
            for (MerchantYeartotalDTO dto : yearDataList) {
                dataMap.put(dto.getYear(), dto);
            }
        }

        List<Map<String, Object>> resultList = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();

        // 2. 循环最近 5 年（例如 2026, 2025, 2024, 2023, 2022）
        for (int i = 0; i < 5; i++) {
            int targetYear = currentYear - i;
            String yearStr = String.valueOf(targetYear);

            Map<String, Object> yearMap = new HashMap<>();
            yearMap.put("year", yearStr);

            if (dataMap.containsKey(yearStr)) {
                MerchantYeartotalDTO dto = dataMap.get(yearStr);
                // 当年总流水
                yearMap.put("totalFlowAmount", dto.getFlowAmount() != null ?
                        dto.getFlowAmount().setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO.setScale(2));
                // 当年总订单
                yearMap.put("totalOrderCount", dto.getOrderCount() != null ? dto.getOrderCount() : 0);
            } else {
                // 3. 补零逻辑：没有数据的年份返回 0
                yearMap.put("totalFlowAmount", BigDecimal.ZERO.setScale(2));
                yearMap.put("totalOrderCount", 0);
            }
            resultList.add(yearMap);
        }

        return Result.success(resultList);
    }

    /**
     * 获取商家最近 N 天的纯收益趋势
     */
    @Override
    public Result<List<Map<String, Object>>> getRecentMerchantProfitTrend(Integer merchantId, Integer days) {
        // 1. 校验商家有效性
        if (merchantId == null || !merchanttotalDao.checkMerchantValid(merchantId)) {
            return Result.error("无效的商家ID或商家不存在");
        }

        List<Map<String, Object>> trendList = new ArrayList<>();
        LocalDate today = LocalDate.now();

        // 2. 循环生成最近 N 天的数据，处理日期补零逻辑
        for (int i = days - 1; i >= 0; i--) {
            LocalDate targetDate = today.minusDays(i);
            String dateStr = targetDate.toString(); // 生成 yyyy-MM-dd 格式日期

            // 3. 调用你刚刚在 MerchanttotalDao 中定义的纯收益查询接口
            List<String> dailyProfits = merchanttotalDao.selectPureProfitByDate(merchantId, dateStr);

            // 4. 高精度累加当天的商家收益 (对应表中的 merchantProfit 字段)
            BigDecimal daySum = BigDecimal.ZERO;
            if (dailyProfits != null && !dailyProfits.isEmpty()) {
                for (String profitStr : dailyProfits) {
                    if (profitStr != null) {
                        try {
                            daySum = daySum.add(new BigDecimal(profitStr));
                        } catch (Exception ignored) {} // 防止脏数据导致转换异常
                    }
                }
            }

            // 5. 封装结果，确保保留两位小数
            Map<String, Object> item = new HashMap<>();
            item.put("statDate", dateStr);
            // 这里的 pureProfit 对应 image_ab5547.png 图表所需的数值
            item.put("pureProfit", daySum.setScale(2, RoundingMode.HALF_UP));

            trendList.add(item);
        }

        return Result.success(trendList);
    }
}