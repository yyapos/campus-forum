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
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mysql.cj.util.TimeUtil.DATE_FORMATTER;

@Service
public class CategoryStatServiceImpl implements CategoryStatService {

    @Autowired
    private CategoryStatDao categoryStatDao;
    private static final DateTimeFormatter MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter PERIOD_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    @Override
    public Result<IPage<CategoryStatDTO>> getDailyCategoryStat(Map<String, Object> paramMap) {
        // 1. 解析分页参数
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

        // 2. 分页查询年度统计数据（现在按年度统计）
        IPage<CategoryStatDTO> page = new Page<>(pageNum, pageSize);
        IPage<CategoryStatDTO> statPage;
        try {
            statPage = categoryStatDao.selectAllCategoryStat(page);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("年度统计数据查询失败：" + e.getMessage());
        }

        // 3. 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        statPage.getRecords().forEach(dto -> {
            dto.setOperateTime(operateTime);
        });

        return Result.success(statPage);
    }
    // 时间+品类组合查询核心逻辑（只返回统计时间等于传入日期的数据）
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

        // 2. 解析统计日期（可选）
        String statDateStr = null;
        if (paramMap.get("statDate") != null && StringUtils.hasText(paramMap.get("statDate").toString())) {
            try {
                statDateStr = paramMap.get("statDate").toString().trim();
                // 验证日期格式
                LocalDate.parse(statDateStr, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                return Result.error("统计日期格式错误！正确格式：yyyy-MM-dd（如2025-12-12）");
            }
        }

        // 3. 解析品类名称（可选）
        String goodsTypeName = null;
        if (paramMap.get("goodsTypeName") != null && StringUtils.hasText(paramMap.get("goodsTypeName").toString())) {
            goodsTypeName = paramMap.get("goodsTypeName").toString().trim();
        }

        // 4. 验证至少有一个查询条件（如果两个都为空，允许查询全部）
        // 两个都为空，允许查询所有数据（分页查询全部）

        // 5. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();

        if (statDateStr != null) {
            queryCondition.put("statDate", statDateStr);  // 传入原始日期字符串
        }

        if (goodsTypeName != null) {
            queryCondition.put("goodsTypeName", goodsTypeName);
        }

        // 6. 分页+条件查询
        IPage<CategoryStatDTO> page = new Page<>(pageNum, pageSize);
        IPage<CategoryStatDTO> statPage;
        try {
            // 使用原来的方法签名，传递page对象和condition
            statPage = categoryStatDao.selectCategoryStatByCondition(page, queryCondition);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("条件查询失败：" + e.getMessage());
        }

        // 7. 检查查询结果是否为空，并给出提示（可选，根据需要调整）
        if (statPage.getRecords().isEmpty()) {
            StringBuilder errorMsg = new StringBuilder();
            errorMsg.append("没有找到");

            if (goodsTypeName != null) {
                errorMsg.append("品类【").append(goodsTypeName).append("】");
                if (statDateStr != null) {
                    errorMsg.append("在统计日期【").append(statDateStr).append("】");
                }
            } else if (statDateStr != null) {
                errorMsg.append("统计日期【").append(statDateStr).append("】");
            } else {
                errorMsg.append("相关");
            }

            errorMsg.append("的统计数据。");
            return Result.error(errorMsg.toString());
        }

        // 8. 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        final LocalDateTime finalOperateTime = operateTime;

        statPage.getRecords().forEach(dto -> {
            dto.setOperateTime(finalOperateTime);

            // 如果totalMonthlyFlow为null，设置为totalDealAmount
            if (dto.getTotalMonthlyFlow() == null && dto.getTotalDealAmount() != null) {
                dto.setTotalMonthlyFlow(dto.getTotalDealAmount());
            }
        });

        return Result.success(statPage);
    }
    /**
     * 查询父类下统计时间对应周期的每日流水（上个统计时间之后到当前统计时间）
     */
    @Override
    public Result<IPage<DailyFlowDTO>> queryMonthDailyFlow(Map<String, Object> paramMap) {
        // 1. 解析分页参数
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString().trim());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 30;
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString().trim());
                pageSize = (pageSize < 1 || pageSize > 100) ? 30 : pageSize;
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~100）");
            }
        }

        // 2. 解析核心参数
        // 2.1 父类ID（必传）
        Integer parentGoodsTypeId = null;
        if (paramMap.get("parentGoodsTypeId") != null) {
            try {
                parentGoodsTypeId = Integer.parseInt(paramMap.get("parentGoodsTypeId").toString().trim());
                if (parentGoodsTypeId < 1) {
                    return Result.error("父类ID必须为正整数");
                }
            } catch (NumberFormatException e) {
                return Result.error("父类ID格式错误！请输入数字（如1、2）");
            }
        } else {
            return Result.error("父类ID不能为空");
        }

        // 2.2 统计日期（必传，格式：yyyy-MM-dd）
        String statDate = null;
        if (paramMap.get("statDate") != null) {
            try {
                statDate = paramMap.get("statDate").toString().trim();
                LocalDate.parse(statDate, PERIOD_FORMATTER);
            } catch (DateTimeParseException e) {
                return Result.error("统计日期格式错误！正确格式：yyyy-MM-dd");
            }
        } else {
            return Result.error("统计日期不能为空");
        }

        // 2.3 子类名称（非必传）
        String childGoodsTypeName = null;
        if (paramMap.get("childGoodsTypeName") != null && StringUtils.hasText(paramMap.get("childGoodsTypeName").toString())) {
            childGoodsTypeName = paramMap.get("childGoodsTypeName").toString().trim();
        }

        // 3. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("parentGoodsTypeId", parentGoodsTypeId);
        queryCondition.put("statDate", statDate);

        if (childGoodsTypeName != null) {
            queryCondition.put("childGoodsTypeName", childGoodsTypeName);
        }
        queryCondition.put("offset", (pageNum - 1) * pageSize);
        queryCondition.put("limit", pageSize);

        // 4. 查询流水
        List<DailyFlowDTO> flowList;
        try {
            flowList = categoryStatDao.selectMonthDailyFlow(queryCondition);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("统计周期流水查询失败：" + e.getMessage());
        }

        // 5. 空数据校验和错误信息更新
        if (flowList == null || flowList.isEmpty()) {
            // 获取父类名称用于错误提示
            String parentName = getParentNameById(parentGoodsTypeId);

            StringBuilder errorMsg = new StringBuilder();
            errorMsg.append("父类【").append(parentName).append("】");
            errorMsg.append("在统计日期【").append(statDate).append("】");
            errorMsg.append("的统计周期内没有找到流水数据。\n");
            errorMsg.append("可能原因：\n");
            errorMsg.append("1. 该日期不是有效的统计时间\n");
            errorMsg.append("2. 该统计周期内确实没有订单\n");
            errorMsg.append("3. 品类名称不匹配（请检查大小写和空格）");

            return Result.error(errorMsg.toString());
        }

        // 6. 组装分页结果
        IPage<DailyFlowDTO> page = new Page<>(pageNum, pageSize);

        // 修改：现在每个品类只有一条记录，总记录数就是品类数
        page.setTotal(flowList.size());
        page.setRecords(flowList);

        // 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        page.getRecords().forEach(dto -> dto.setOperateTime(operateTime));

        return Result.success(page);
    }

    // 根据ID获取父类名称
    private String getParentNameById(Integer parentGoodsTypeId) {
        try {
            // 这里需要查询数据库获取品类名称
            // 简单实现：返回ID字符串
            return "ID:" + parentGoodsTypeId;
        } catch (Exception e) {
            return "未知品类";
        }
    }
    /**
     * 检查传入的日期是否是统计时间
     */
    private boolean checkIfStatDate(String parentGoodsTypeName, String statDate) {
        try {
            // 查询该父类是否有这个统计日期的数据
            Map<String, Object> queryCondition = new HashMap<>();
            queryCondition.put("goodsTypeName", parentGoodsTypeName);
            queryCondition.put("statDate", statDate);

            // 这里需要一个新的DAO方法来检查
            // 或者使用现有的selectCategoryStatByCondition查询
            // 简化实现：假设总是true，实际应该查询数据库
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public Result<IPage<MonthlyFlowDTO>> queryYearMonthlyFlow(Map<String, Object> paramMap) {
        // 1. 解析分页参数
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString().trim());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 6;
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString().trim());
                pageSize = (pageSize < 1 || pageSize > 12) ? 6 : pageSize;
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~12）");
            }
        }

        // 2. 解析核心参数
        // 父类ID（必传）
        Integer parentGoodsTypeId = null;
        if (paramMap.get("parentGoodsTypeId") != null) {
            try {
                parentGoodsTypeId = Integer.parseInt(paramMap.get("parentGoodsTypeId").toString().trim());
                if (parentGoodsTypeId < 1) {
                    return Result.error("父类ID必须为正整数");
                }
            } catch (NumberFormatException e) {
                return Result.error("父类ID格式错误！请输入数字（如1、2）");
            }
        } else {
            return Result.error("父类ID不能为空");
        }

        // 年份（必传）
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

        // 3. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("parentGoodsTypeId", parentGoodsTypeId);
        queryCondition.put("year", year);
        queryCondition.put("offset", (pageNum - 1) * pageSize);
        queryCondition.put("limit", pageSize);

        // 4. 分页查询
        IPage<MonthlyFlowDTO> page = new Page<>(pageNum, pageSize);
        page.setTotal(12); // 固定12个月
        try {
            List<MonthlyFlowDTO> records = categoryStatDao.selectYearMonthlyFlow(queryCondition);
            page.setRecords(records);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("父类年度月度流水查询失败：" + e.getMessage());
        }

        // 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        final LocalDateTime finalOperateTime = operateTime;
        page.getRecords().forEach(dto -> dto.setOperateTime(finalOperateTime));

        return Result.success(page);
    }
    @Override
    public Result<IPage<AnnualMultiYearFlowDTO>> queryMultiYearFlow(Map<String, Object> paramMap) {
        // 1. 解析分页参数
        Integer pageNum = 1;
        if (paramMap.get("pageNum") != null) {
            try {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString().trim());
                pageNum = pageNum < 1 ? 1 : pageNum;
            } catch (NumberFormatException e) {
                return Result.error("页码必须为正整数");
            }
        }

        Integer pageSize = 5;
        if (paramMap.get("pageSize") != null) {
            try {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString().trim());
                pageSize = (pageSize < 1 || pageSize > 20) ? 5 : pageSize;
            } catch (NumberFormatException e) {
                return Result.error("页大小必须为正整数（1~20）");
            }
        }

        // 2. 解析核心参数
        // 父类ID（必传）
        Integer parentGoodsTypeId = null;
        if (paramMap.get("parentGoodsTypeId") != null) {
            try {
                parentGoodsTypeId = Integer.parseInt(paramMap.get("parentGoodsTypeId").toString().trim());
                if (parentGoodsTypeId < 1) {
                    return Result.error("父类ID必须为正整数");
                }
            } catch (NumberFormatException e) {
                return Result.error("父类ID格式错误！请输入数字（如1、2）");
            }
        } else {
            return Result.error("父类ID不能为空");
        }

        // 起始年份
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

        // 结束年份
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

        // 3. 计算总年份数
        int totalYears = endYear - startYear + 1;
        int offset = (pageNum - 1) * pageSize;

        // 4. 封装查询条件
        Map<String, Object> queryCondition = new HashMap<>();
        queryCondition.put("parentGoodsTypeId", parentGoodsTypeId);
        queryCondition.put("startYear", startYear);
        queryCondition.put("endYear", endYear);
        queryCondition.put("offset", offset);
        queryCondition.put("limit", pageSize);

        // 5. 分页查询
        IPage<AnnualMultiYearFlowDTO> page = new Page<>(pageNum, pageSize);
        page.setTotal(totalYears);
        try {
            List<AnnualMultiYearFlowDTO> records = categoryStatDao.selectMultiYearFlow(queryCondition);
            page.setRecords(records);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("父类多年度流水查询失败：" + e.getMessage());
        }

        // 补充操作时间
        LocalDateTime operateTime = LocalDateTime.now();
        final LocalDateTime finalOperateTime = operateTime;
        page.getRecords().forEach(dto -> dto.setOperateTime(finalOperateTime));

        return Result.success(page);
    }

    /**
     * 校验子类是否属于指定父类（需补充DAO查询实现）
     */
    private boolean isChildOfParent(Integer childGoodsTypeId, String parentGoodsTypeName) {
        // 实际需实现：查询t_goodstype的递归关系，校验childGoodsTypeId是否属于parentGoodsTypeName的子类
        // 此处为简化实现，可根据实际DAO补充
        try {
            // 示例：查询子类的顶级父类名称是否匹配
            String topParentName = categoryStatDao.selectTopParentName(childGoodsTypeId);
            return parentGoodsTypeName.equals(topParentName);
        } catch (Exception e) {
            return false;
        }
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
