package com.shenkong.service.impl;

import com.shenkong.dao.MerchanttotalDao;
import com.shenkong.dto.MerchantMonthiltotalDTO;
import com.shenkong.dto.MerchantYeartotalDTO;
import com.shenkong.dto.MerchantdailytotalDTO;
import com.shenkong.service.MerchanttotalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MerchanttotalServiceImpl implements MerchanttotalService {

    @Autowired
    private MerchanttotalDao merchanttotalDao;

    // 日期格式化器：statDate（yyyy-MM-dd）、operationTime（yyyy-MM-dd HH:mm:ss）
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 分页参数处理工具方法
    private void handlePageParam(Map<String, Object> param) {
        Integer pageNum = param.get("pageNum") == null ? 1 : (Integer) param.get("pageNum");
        Integer pageSize = param.get("pageSize") == null ? 10 : (Integer) param.get("pageSize");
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
    public Map<String, Object> getMonthTotalList(Map<String, Object> queryParam) {
        handlePageParam(queryParam);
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

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("pages", pages);
        result.put("list", formattedList);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    /**
     * 日详情：查指定商家+指定月份的每日数据
     */
    @Override
    public Map<String, Object> getDayDetailList(Map<String, Object> queryParam) {
        // 校验商家有效性
        Integer merchantId = (Integer) queryParam.get("merchantId");
        if (merchantId == null || merchantId <= 0 || !merchanttotalDao.checkMerchantValid(merchantId)) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("msg", "该商家不存在或未审核通过/已删除");
            error.put("data", null);
            return error;
        }

        handlePageParam(queryParam);
        Integer pageNum = (Integer) queryParam.get("pageNum");
        Integer pageSize = (Integer) queryParam.get("pageSize");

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

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("pages", pages);
        result.put("list", formattedList);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }

    /**
     * 年统计：查指定年份的所有商家（或指定商家）的年数据
     */
    @Override
    public Map<String, Object> getYearTotalList(Map<String, Object> queryParam) {
        handlePageParam(queryParam);
        Integer pageNum = (Integer) queryParam.get("pageNum");
        Integer pageSize = (Integer) queryParam.get("pageSize");

        List<MerchantYeartotalDTO> list = merchanttotalDao.selectYearTotalList(queryParam);
        Long total = merchanttotalDao.selectYearTotalCount(queryParam);
        Integer pages = total == 0 ? 0 : (int) Math.ceil((double) total / pageSize);

        // 格式化操作时间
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

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("pages", pages);
        result.put("list", formattedList);
        result.put("pageNum", pageNum);
        result.put("pageSize", pageSize);
        return result;
    }
}