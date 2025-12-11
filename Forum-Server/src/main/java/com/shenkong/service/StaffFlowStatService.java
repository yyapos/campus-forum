package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.*;
import com.shenkong.vo.*;
import org.springframework.stereotype.Service;


public interface StaffFlowStatService {
    //分页查询所有服务人员的流水统计
    IPage<StaffFlowStatDetailVO> pageQuery(StaffFlowStatPageQueryDTO dto);
    //分页查询指定人员指定月份的每日流水
    IPage<StaffDailyFlowVO> pageQueryDailyFlow(StaffDailyFlowQueryDTO dto);
    //年度汇总流水查询
    IPage<StaffAnnualFlowVO> pageQueryAnnualFlow(StaffAnnualFlowQueryDTO dto);
    //多年流水查询
    IPage<StaffMultiYearFlowVO> pageQueryMultiYearFlow(StaffMultiYearFlowQueryDTO dto);
    //查询个人某天流水
    StaffDaySingleFlowVO selectStaffDaySingleFlow(StaffDaySingleFlowQueryDTO dto);
}
