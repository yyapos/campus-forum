package com.shenkong.service.impl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.StaffFlowStatDao;
import com.shenkong.dto.StaffAnnualFlowQueryDTO;
import com.shenkong.dto.StaffDailyFlowQueryDTO;
import com.shenkong.dto.StaffFlowStatPageQueryDTO;
import com.shenkong.dto.StaffMultiYearFlowQueryDTO;
import com.shenkong.service.StaffFlowStatService;
import com.shenkong.vo.StaffAnnualFlowVO;
import com.shenkong.vo.StaffDailyFlowVO;
import com.shenkong.vo.StaffFlowStatDetailVO;
import com.shenkong.vo.StaffMultiYearFlowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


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
}