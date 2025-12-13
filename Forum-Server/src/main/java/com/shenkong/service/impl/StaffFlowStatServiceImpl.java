package com.shenkong.service.impl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.StaffFlowStatDao;
import com.shenkong.dto.*;
import com.shenkong.service.StaffFlowStatService;
import com.shenkong.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;


/**
 * 服务人员流水统计Service实现类
 */
@Service
public class StaffFlowStatServiceImpl implements StaffFlowStatService {

    @Autowired
    private StaffFlowStatDao staffFlowStatDao;

    @Override
    public IPage<StaffFlowStatDetailVO> pageQuery(StaffFlowStatPageQueryDTO dto) {
        Page<StaffFlowStatDetailVO> page = new Page<>(
                dto.getPageNum(),  // 当前页
                dto.getPageSize()  // 页大小
        );
        return staffFlowStatDao.pageQueryStaffFlowStat(page, dto);
    }
    //每日流水查询
    @Override
    public IPage<StaffDailyFlowVO> pageQueryDailyFlow(StaffDailyFlowQueryDTO dto) {
        Page<StaffDailyFlowVO> page = new Page<>(
                dto.getPageNum() == null ? 1 : dto.getPageNum(),
                dto.getPageSize() == null ? 31 : dto.getPageSize()
        );
        return staffFlowStatDao.pageQueryDailyFlow(page, dto);
    }
    //年度汇总流水查询实现
    @Override
    public IPage<StaffAnnualFlowVO> pageQueryAnnualFlow(StaffAnnualFlowQueryDTO dto) {
        Page<StaffAnnualFlowVO> page = new Page<>(
                dto.getPageNum() == null ? 1 : dto.getPageNum(),
                dto.getPageSize() == null ? 12 : dto.getPageSize()
        );
        return staffFlowStatDao.pageQueryAnnualFlow(page, dto);
    }
    //多年流水查询实现
    @Override
    public IPage<StaffMultiYearFlowVO> pageQueryMultiYearFlow(StaffMultiYearFlowQueryDTO dto) {
        // 计算年份数量，自动适配页大小（默认覆盖所有年份）
        int yearCount = Integer.parseInt(dto.getEndYear()) - Integer.parseInt(dto.getStartYear()) + 1;
        int pageSize = dto.getPageSize() == null ? yearCount : dto.getPageSize();

        Page<StaffMultiYearFlowVO> page = new Page<>(
                dto.getPageNum() == null ? 1 : dto.getPageNum(),
                pageSize
        );
        return staffFlowStatDao.pageQueryMultiYearFlow(page, dto);
    }
    //查询个人某月流水
    @Override
    public StaffDaySingleFlowVO selectStaffDaySingleFlow(StaffDaySingleFlowQueryDTO dto) {
        // 校验：statDate必须属于statMonth对应的月份
        try {
            // 解析statMonth为“年月”对象
            YearMonth targetMonth = YearMonth.parse(
                    dto.getStatMonth(),
                    DateTimeFormatter.ofPattern("yyyy-MM")
            );
            // 解析statDate为“日期”对象
            LocalDate targetDate = LocalDate.parse(dto.getStatDate());
            // 判断日期的年月是否与目标月份一致
            YearMonth dateMonth = YearMonth.from(targetDate);
            if (!dateMonth.equals(targetMonth)) {
                throw new IllegalArgumentException("统计日期不属于当前查询月份");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("日期/月份格式错误");
        }

        // 校验通过后查询
        return staffFlowStatDao.selectStaffDaySingleFlow(dto);
    }
}