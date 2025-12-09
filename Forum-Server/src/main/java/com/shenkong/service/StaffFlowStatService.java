package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.StaffAnnualFlowQueryDTO;
import com.shenkong.dto.StaffDailyFlowQueryDTO;
import com.shenkong.dto.StaffFlowStatPageQueryDTO;
import com.shenkong.dto.StaffMultiYearFlowQueryDTO;
import com.shenkong.vo.StaffAnnualFlowVO;
import com.shenkong.vo.StaffDailyFlowVO;
import com.shenkong.vo.StaffFlowStatDetailVO;
import com.shenkong.vo.StaffMultiYearFlowVO;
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
}
