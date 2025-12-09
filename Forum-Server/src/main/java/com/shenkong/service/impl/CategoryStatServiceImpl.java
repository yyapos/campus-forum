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
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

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
}
