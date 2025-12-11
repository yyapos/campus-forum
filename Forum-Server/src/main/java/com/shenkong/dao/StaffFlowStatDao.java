package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.*;
import com.shenkong.vo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StaffFlowStatDao {
    //页查询所有服务人员的流水统计数据
    IPage<StaffFlowStatDetailVO> pageQueryStaffFlowStat(
            Page<StaffFlowStatDetailVO> page,
            @Param("dto") StaffFlowStatPageQueryDTO dto
    );
    //分页查询指定人员指定月份的每日流水
    IPage<StaffDailyFlowVO> pageQueryDailyFlow(
            Page<StaffDailyFlowVO> page,
            @Param("dto") StaffDailyFlowQueryDTO dto
    );
    //年度汇总流水查询
    IPage<StaffAnnualFlowVO> pageQueryAnnualFlow(Page<StaffAnnualFlowVO> page, @Param("dto") StaffAnnualFlowQueryDTO dto);
    //多年流水查询
    IPage<StaffMultiYearFlowVO> pageQueryMultiYearFlow(Page<StaffMultiYearFlowVO> page, @Param("dto") StaffMultiYearFlowQueryDTO dto);
    //查询个人某天流水
    StaffDaySingleFlowVO selectStaffDaySingleFlow(@Param("dto") StaffDaySingleFlowQueryDTO dto);
}
