package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.StaffAnnualFlowQueryDTO;
import com.shenkong.dto.StaffDailyFlowQueryDTO;
import com.shenkong.dto.StaffFlowStatPageQueryDTO;
import com.shenkong.dto.StaffMultiYearFlowQueryDTO;
import com.shenkong.service.StaffFlowStatService;
import com.shenkong.util.Result;
import com.shenkong.vo.StaffAnnualFlowVO;
import com.shenkong.vo.StaffDailyFlowVO;
import com.shenkong.vo.StaffFlowStatDetailVO;
import com.shenkong.vo.StaffMultiYearFlowVO;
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
}
