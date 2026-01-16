package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.*;
import com.shenkong.service.StaffFlowStatService;
import com.shenkong.util.Result;
import com.shenkong.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/serviceStaffFlow")
public class StaffFlowStatController {
    @Autowired
    private StaffFlowStatService staffFlowStatService;
    @RequestMapping("/getAllMonthServiceFlow")
    public Result<Map<String, Object>> pageQuery(@RequestBody StaffFlowStatPageQueryDTO dto) {
        try {
            IPage<StaffFlowStatDetailVO> ipage = staffFlowStatService.pageQuery(dto);
            Map<String, Object> data = new HashMap<>();
            data.put("records", ipage.getRecords()); // 数据列表
            data.put("total", ipage.getTotal());     // 总条数
            data.put("size", ipage.getSize());       // 页大小
            data.put("current", ipage.getCurrent()); // 当前页
            data.put("pages", ipage.getPages());     // 总页数

            return Result.success(data);
        } catch (Exception e) {
            // 异常时返回错误信息
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    //每日流水查询接口
    @RequestMapping("/getDailyFlow")
    public Result<Map<String, Object>> pageQueryDailyFlow(@Validated @RequestBody StaffDailyFlowQueryDTO dto) {
        try {
            IPage<StaffDailyFlowVO> ipage = staffFlowStatService.pageQueryDailyFlow(dto);
            Map<String, Object> data = new HashMap<>();
            data.put("records", ipage.getRecords()); // 每日流水列表（无数据补零）
            data.put("total", ipage.getTotal());     // 总天数（如31天）
            data.put("size", ipage.getSize());       // 页大小
            data.put("current", ipage.getCurrent()); // 当前页
            data.put("pages", ipage.getPages());     // 总页数

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询每日流水失败：" + e.getMessage());
        }
    }
    //年度汇总流水接口
    @RequestMapping("/getAnnualFlow")
    public Result<Map<String, Object>> pageQueryAnnualFlow(@Validated @RequestBody StaffAnnualFlowQueryDTO dto) {
        try {
            IPage<StaffAnnualFlowVO> ipage = staffFlowStatService.pageQueryAnnualFlow(dto);
            Map<String, Object> data = new HashMap<>();
            data.put("records", ipage.getRecords()); // 12个月的汇总数据（无数据补0）
            data.put("total", ipage.getTotal());     // 总条数（固定12）
            data.put("size", ipage.getSize());       // 页大小
            data.put("current", ipage.getCurrent()); // 当前页
            data.put("pages", ipage.getPages());     // 总页数
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询年度汇总流水失败：" + e.getMessage());
        }
    }
    //多年流水查询接口
    @RequestMapping("/getMultiYearFlow")
    public Result<Map<String, Object>> pageQueryMultiYearFlow(@Validated @RequestBody StaffMultiYearFlowQueryDTO dto) {
        try {
            IPage<StaffMultiYearFlowVO> ipage = staffFlowStatService.pageQueryMultiYearFlow(dto);
            Map<String, Object> data = new HashMap<>();
            data.put("records", ipage.getRecords()); // 年份范围的汇总数据（无数据补0）
            data.put("total", ipage.getTotal());     // 总年份数
            data.put("size", ipage.getSize());       // 页大小
            data.put("current", ipage.getCurrent()); // 当前页
            data.put("pages", ipage.getPages());     // 总页数

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询多年流水失败：" + e.getMessage());
        }
    }
    /**
     * 分页查询个人某天流水
     */
    @RequestMapping("/getDaySingleFlow")
    public Result<Map<String, Object>> selectStaffDaySingleFlow(@Validated @RequestBody StaffDaySingleFlowQueryDTO dto) {
        try {
            StaffDaySingleFlowVO flowVO = staffFlowStatService.selectStaffDaySingleFlow(dto);

            // 构造返回结构（兼容前端习惯，保留records数组，去掉冗余分页字段）
            Map<String, Object> data = new HashMap<>();
            data.put("records", flowVO == null ? null : new Object[]{flowVO}); // 数组形式保持一致
            data.put("total", 1); // 固定1条
            data.put("size", 1);
            data.put("current", 1);
            data.put("pages", 1);

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("查询个人某天流水失败：" + e.getMessage());
        }
    }
}
