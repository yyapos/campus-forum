package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.AnnualMultiYearFlowDTO;
import com.shenkong.dto.CategoryStatDTO;
import com.shenkong.dto.DailyFlowDTO;
import com.shenkong.dto.MonthlyFlowDTO;
import com.shenkong.service.CategoryStatService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/categoryStat")
public class CategoryStatController {

    @Autowired
    private CategoryStatService categoryStatService;

    /**
     * 查询指定日期的品类统计数据
     * @param
     * @return 各品类的统计结果
     */
    @RequestMapping("/getDailyStat")
    public Result<IPage<CategoryStatDTO>> getDailyStat(@RequestBody Map<String, Object> paramMap) {
        // 仅这一行代码：调用Service，直接返回结果
        return categoryStatService.getDailyCategoryStat(paramMap);
    }
    //时间+品类组合查询接口
    @PostMapping("/queryByCondition")
    public Result<IPage<CategoryStatDTO>> queryByCondition(@RequestBody Map<String, Object> paramMap) {
        // 仅调用Service，参数解析/条件拼接全部在Service层
        return categoryStatService.queryCategoryStatByCondition(paramMap);
    }
    //查询某个品类某年每月每日的流水
    @PostMapping("/queryYearDailyFlow")
    public Result<IPage<DailyFlowDTO>> queryMonthDailyFlow(@RequestBody Map<String, Object> paramMap) {
        return categoryStatService.queryMonthDailyFlow(paramMap);
    }
    //查询品类某年12个月流水（带分页，无数据补0）
    @PostMapping("/queryYearMonthlyFlow")
    public Result<IPage<MonthlyFlowDTO>> queryYearMonthlyFlow(@RequestBody Map<String, Object> paramMap) {
        return categoryStatService.queryYearMonthlyFlow(paramMap);
    }
    //查询品类某几年流水（带分页，无数据补0）
    @PostMapping("/queryMultiYearFlow")
    public Result<IPage<AnnualMultiYearFlowDTO>> queryMultiYearFlow(@RequestBody Map<String, Object> paramMap) {
        return categoryStatService.queryMultiYearFlow(paramMap);
    }
    @PostMapping("/queryDaySingleFlow")
    public Result<Map<String, Object>> queryCategoryDaySingleFlow(@RequestBody Map<String, Object> paramMap) {
        Result<DailyFlowDTO> result = categoryStatService.queryCategoryDaySingleFlow(paramMap);
        if (result.getCode() != 200) {
            return Result.error(result.getMsg());
        }
        // 构造分页风格返回结构
        Map<String, Object> data = new HashMap<>();
        data.put("total", 1);
        data.put("current", 1);
        data.put("pages", 1);
        data.put("size", 1);
        data.put("records", new Object[]{result.getData()});
        return Result.success(data);
    }
}