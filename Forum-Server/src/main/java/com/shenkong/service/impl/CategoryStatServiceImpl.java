package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.CategoryStatDao;
import com.shenkong.dto.CategoryStatDTO;
import com.shenkong.service.CategoryStatService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mysql.cj.util.TimeUtil.DATE_FORMATTER;

@Service
public class CategoryStatServiceImpl implements CategoryStatService {

    @Autowired
    private CategoryStatDao categoryStatDao;

    @Override
    public Result<IPage<CategoryStatDTO>> getDailyCategoryStat(Map<String, Object> paramMap) {
        // 1. 仅解析分页参数（无日期）
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 10;
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = (pageSize < 1 || pageSize > 100) ? 10 : pageSize;
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~100）");
            }
        }

        // 2. 分页查询全量数据（无日期筛选）
        IPage<CategoryStatDTO> page = new Page<>(pageNum, pageSize);
        IPage<CategoryStatDTO> statPage;
        try {
            statPage = categoryStatDao.selectAllCategoryStat(page); // 调用新的DAO方法
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("统计数据查询失败：" + e.getMessage());
        }

        // 3. 补充操作时间（statTime设为null，无日期筛选）
        LocalDateTime operateTime = LocalDateTime.now();
        statPage.getRecords().forEach(dto -> {
            dto.setOperateTime(operateTime);
        });

        return Result.success(statPage);
    }
    // 新增：时间+品类组合查询核心逻辑
    @Override
    public Result<IPage<CategoryStatDTO>> queryCategoryStatByCondition(Map<String, Object> paramMap) {
        // 1. 解析分页参数（默认值）
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 10;
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString());
                pageSize = (pageSize < 1 || pageSize > 100) ? 10 : pageSize;
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~100）");
            }
        }

        // 2. 解析单个统计日期（替换原时间段）
        LocalDateTime statDateStart = null; // 统计日期当天00:00:00
        LocalDateTime statDateEnd = null;   // 统计日期当天23:59:59
        String statDateStr = null;          // 前端传入的统计日期（yyyy-MM-dd）
        if (paramMap.get("statDate") != null && StringUtils.hasText(paramMap.get("statDate").toString())) {
            try {
                statDateStr = paramMap.get("statDate").toString().trim();
                LocalDate statDate = LocalDate.parse(statDateStr, DATE_FORMATTER);
                statDateStart = LocalDateTime.of(statDate, LocalTime.MIN); // 当天0点
                statDateEnd = LocalDateTime.of(statDate, LocalTime.MAX);   // 当天23点59分59秒
            } catch (DateTimeParseException e) {
                return Result.error("统计日期格式错误！正确格式：yyyy-MM-dd");
            }
        }

        // 3. 解析品类名称（支持模糊查询）
        String categoryName = null;
        if (paramMap.get("categoryName") != null && StringUtils.hasText(paramMap.get("categoryName").toString())) {
            categoryName = paramMap.get("categoryName").toString().trim();
        }

        // 4. 封装查询条件（传给DAO）
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("statDateStart", statDateStart);
        queryCondition.put("statDateEnd", statDateEnd);
        queryCondition.put("categoryName", categoryName);
        queryCondition.put("statDateStr", statDateStr); // 前端传入的原始日期字符串

        // 5. 分页+条件查询
        IPage<CategoryStatDTO> page = new Page<>(pageNum, pageSize);
        IPage<CategoryStatDTO> statPage;
        try {
            statPage = categoryStatDao.selectCategoryStatByCondition(page, queryCondition);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("条件查询失败：" + e.getMessage());
        }

        // 6. 补充时间字段（解决Lambda final问题）
        LocalDateTime operateTime = LocalDateTime.now();
        // 创建final临时变量
        final String finalStatDateStr = statDateStr;
        final LocalDateTime finalOperateTime = operateTime;

        // Lambda内引用final变量
        statPage.getRecords().forEach(dto -> {
            dto.setOperateTime(finalOperateTime);
            // 若SQL未返回statTime，设为传入的统计日期/当前时间
            if (dto.getStatTime() == null) {
                if (finalStatDateStr != null) {
                    // statTime设为传入的统计日期（转LocalDateTime）
                    dto.setStatTime(LocalDate.parse(finalStatDateStr, DATE_FORMATTER).atStartOfDay());
                } else {
                    dto.setStatTime(finalOperateTime);
                }
            }
        });

        return Result.success(statPage);
    }
}
