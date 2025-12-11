package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.CategoryStatDao;
import com.shenkong.dto.AnnualMultiYearFlowDTO;
import com.shenkong.dto.CategoryStatDTO;
import com.shenkong.dto.DailyFlowDTO;
import com.shenkong.dto.MonthlyFlowDTO;
import com.shenkong.service.CategoryStatService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.*;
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
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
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
            statPage = categoryStatDao.selectAllCategoryStat(page);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("统计数据查询失败：" + e.getMessage());
        }

        // 3. 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        statPage.getRecords().forEach(dto -> {
            dto.setOperateTime(operateTime);
        });

        return Result.success(statPage);
    }
    //时间+品类组合查询核心逻辑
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

        // 2. 解析单个统计日期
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

        // 3. 解析品类名称
        String goodsTypeName = null;
        if (paramMap.get("goodsTypeName") != null && StringUtils.hasText(paramMap.get("goodsTypeName").toString())) {
            goodsTypeName = paramMap.get("goodsTypeName").toString().trim();
        }

        // 4. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("statDateStart", statDateStart);
        queryCondition.put("statDateEnd", statDateEnd);
        queryCondition.put("goodsTypeName", goodsTypeName);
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
    @Override
    public Result<IPage<DailyFlowDTO>> queryMonthDailyFlow(Map<String, Object> paramMap) {
        // 1. 解析分页参数（默认值：pageNum=1，pageSize=30）
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString().trim());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 30; // 每页默认30条（适配单月最多31天）
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString().trim());
                pageSize = (pageSize < 1 || pageSize > 100) ? 30 : pageSize; // 限制1~100
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~100）");
            }
        }

        // 2. 解析核心参数
        // 2.1 品类ID（不变）
        Integer goodsTypeId = null;
        if (paramMap.get("goodsTypeId") != null) {
            try {
                goodsTypeId = Integer.parseInt(paramMap.get("goodsTypeId").toString().trim());
                if (goodsTypeId < 1) {
                    return Result.error("品类ID必须为正整数");
                }
            } catch (NumberFormatException e) {
                return Result.error("品类ID格式错误！请输入数字（如1、2）");
            }
        } else {
            return Result.error("品类ID不能为空");
        }

        // 2.2 【核心修改】解析月份（yyyy-MM），替换原年份解析
        String statMonth = null;
        if (paramMap.get("statMonth") != null) {
            try {
                statMonth = paramMap.get("statMonth").toString().trim();
                // 校验月份格式（yyyy-MM）
                YearMonth.parse(statMonth, MONTH_FORMATTER);
            } catch (DateTimeParseException e) {
                return Result.error("月份格式错误！正确格式：yyyy-MM（如2025-12）");
            }
        } else {
            return Result.error("月份不能为空");
        }

        // 3. 计算当月总天数（用于分页总条数）
        YearMonth yearMonth = YearMonth.parse(statMonth, MONTH_FORMATTER);
        int totalDays = yearMonth.lengthOfMonth(); // 当月天数（28/29/30/31）

        // 4. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("goodsTypeId", goodsTypeId);
        queryCondition.put("statMonth", statMonth); // 【修改】year → statMonth
        queryCondition.put("offset", (pageNum - 1) * pageSize);
        queryCondition.put("limit", pageSize);

        // 5. 分页查询
        IPage<DailyFlowDTO> page = new Page<>(pageNum, pageSize);
        page.setTotal(totalDays); // 【修改】总条数=当月天数
        try {
            // 【修改】dao方法名：selectYearDailyFlow → selectMonthDailyFlow
            page.setRecords(categoryStatDao.selectMonthDailyFlow(queryCondition));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("月度每日流水查询失败：" + e.getMessage());
        }

        // 6. 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        page.getRecords().forEach(dto -> dto.setOperateTime(operateTime));

        return Result.success(page);
    }
    // 查询品类某年12个月流水（带分页）
    @Override
    public Result<IPage<MonthlyFlowDTO>> queryYearMonthlyFlow(Map<String, Object> paramMap) {
        // 1. 解析分页参数（默认：pageNum=1，pageSize=6）
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString().trim());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 6; // 每页默认6条（12个月分2页）
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString().trim());
                pageSize = (pageSize < 1 || pageSize > 12) ? 6 : pageSize; // 最大12条（全量）
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~12）");
            }
        }

        // 2. 解析核心参数
        Integer goodsTypeId = null;
        if (paramMap.get("goodsTypeId") != null) {
            try {
                goodsTypeId = Integer.parseInt(paramMap.get("goodsTypeId").toString().trim());
                if (goodsTypeId < 1) {
                    return Result.error("品类ID必须为正整数");
                }
            } catch (NumberFormatException e) {
                return Result.error("品类ID格式错误！请输入数字（如1、2）");
            }
        } else {
            return Result.error("品类ID不能为空");
        }

        Integer year = null;
        if (paramMap.get("year") != null) {
            try {
                year = Integer.parseInt(paramMap.get("year").toString().trim());
                if (year < 1900 || year > 2100) {
                    return Result.error("年份格式错误！请输入1900~2100之间的年份");
                }
            } catch (NumberFormatException e) {
                return Result.error("年份格式错误！请输入数字（如2025）");
            }
        } else {
            return Result.error("年份不能为空");
        }

        // 3. 固定总条数（12个月），计算分页偏移量
        int totalMonths = 12;
        int offset = (pageNum - 1) * pageSize;

        // 4. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("goodsTypeId", goodsTypeId); // 传品类ID
        queryCondition.put("year", year);
        queryCondition.put("offset", offset);
        queryCondition.put("limit", pageSize);

        // 5. 分页查询
        IPage<MonthlyFlowDTO> page = new Page<>(pageNum, pageSize);
        page.setTotal(totalMonths); // 固定总条数12
        try {
            List<MonthlyFlowDTO> records = categoryStatDao.selectYearMonthlyFlow(queryCondition);
            page.setRecords(records);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("年度月度流水查询失败：" + e.getMessage());
        }

        // 6. 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        final LocalDateTime finalOperateTime = operateTime;
        page.getRecords().forEach(dto -> dto.setOperateTime(finalOperateTime));

        return Result.success(page);
    }
    // 查询品类某几年流水（带分页）
    @Override
    public Result<IPage<AnnualMultiYearFlowDTO>> queryMultiYearFlow(Map<String, Object> paramMap) {
        // 1. 解析分页参数（默认：pageNum=1，pageSize=5）
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString().trim());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 5; // 每页默认5条
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString().trim());
                pageSize = (pageSize < 1 || pageSize > 20) ? 5 : pageSize; // 最大20条
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~20）");
            }
        }

        // 2. 解析核心参数
        Integer goodsTypeId = null;
        if (paramMap.get("goodsTypeId") != null) {
            try {
                goodsTypeId = Integer.parseInt(paramMap.get("goodsTypeId").toString().trim());
                if (goodsTypeId < 1) {
                    return Result.error("品类ID必须为正整数");
                }
            } catch (NumberFormatException e) {
                return Result.error("品类ID格式错误！请输入数字（如1、2）");
            }
        } else {
            return Result.error("品类ID不能为空");
        }

        Integer startYear = null;
        if (paramMap.get("startYear") != null) {
            try {
                startYear = Integer.parseInt(paramMap.get("startYear").toString().trim());
                if (startYear < 1900 || startYear > 2100) {
                    return Result.error("起始年份格式错误！请输入1900~2100之间的年份");
                }
            } catch (NumberFormatException e) {
                return Result.error("起始年份格式错误！请输入数字（如2023）");
            }
        } else {
            return Result.error("起始年份不能为空");
        }

        Integer endYear = null;
        if (paramMap.get("endYear") != null) {
            try {
                endYear = Integer.parseInt(paramMap.get("endYear").toString().trim());
                if (endYear < 1900 || endYear > 2100) {
                    return Result.error("结束年份格式错误！请输入1900~2100之间的年份");
                }
            } catch (NumberFormatException e) {
                return Result.error("结束年份格式错误！请输入数字（如2025）");
            }
        } else {
            return Result.error("结束年份不能为空");
        }

        // 校验年份范围
        if (startYear > endYear) {
            return Result.error("起始年份不能大于结束年份");
        }

        // 3. 计算总年份数，用于分页总条数
        int totalYears = endYear - startYear + 1;
        int offset = (pageNum - 1) * pageSize;

        // 4. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("goodsTypeId", goodsTypeId); // 传品类ID
        queryCondition.put("startYear", startYear);
        queryCondition.put("endYear", endYear);
        queryCondition.put("offset", offset);
        queryCondition.put("limit", pageSize);

        // 5. 分页查询
        IPage<AnnualMultiYearFlowDTO> page = new Page<>(pageNum, pageSize);
        page.setTotal(totalYears); // 总条数=结束年份-起始年份+1
        try {
            List<AnnualMultiYearFlowDTO> records = categoryStatDao.selectMultiYearFlow(queryCondition);
            page.setRecords(records);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("多年度流水查询失败：" + e.getMessage());
        }
        LocalDateTime operateTime = LocalDateTime.now();
        final LocalDateTime finalOperateTime = operateTime;
        page.getRecords().forEach(dto -> dto.setOperateTime(finalOperateTime));

        return Result.success(page);
    }
    /**
     * 查询品类某天流水（单条汇总）
     */
    @Override
    public Result<DailyFlowDTO> queryCategoryDaySingleFlow(Map<String, Object> paramMap) {
        // 1. 解析品类ID
        Integer goodsTypeId = null;
        if (paramMap.get("goodsTypeId") != null) {
            try {
                goodsTypeId = Integer.parseInt(paramMap.get("goodsTypeId").toString().trim());
                if (goodsTypeId < 1) {
                    return Result.error("品类ID必须为正整数");
                }
            } catch (NumberFormatException e) {
                return Result.error("品类ID格式错误！请输入数字（如1、2）");
            }
        } else {
            return Result.error("品类ID不能为空");
        }

        // 2. 解析统计日期（yyyy-MM-dd）
        String statDate = null;
        if (paramMap.get("statDate") != null && StringUtils.hasText(paramMap.get("statDate").toString())) {
            try {
                statDate = paramMap.get("statDate").toString().trim();
                // 校验日期格式
                LocalDate.parse(statDate, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                return Result.error("统计日期格式错误！正确格式：yyyy-MM-dd");
            }
        } else {
            return Result.error("统计日期不能为空");
        }

        // 3. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("goodsTypeId", goodsTypeId);
        queryCondition.put("statDate", statDate);

        // 4. 查询某天流水
        DailyFlowDTO flowDTO;
        try {
            flowDTO = categoryStatDao.selectCategoryDaySingleFlow(queryCondition);
            // 补充操作时间（若SQL未返回）
            if (flowDTO != null && flowDTO.getOperateTime() == null) {
                flowDTO.setOperateTime(LocalDateTime.now());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询品类某天流水失败：" + e.getMessage());
        }

        return Result.success(flowDTO);
    }
}
