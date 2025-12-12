package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.AnnualMultiYearFlowDTO;
import com.shenkong.dto.CategoryStatDTO;
import com.shenkong.dto.DailyFlowDTO;
import com.shenkong.dto.MonthlyFlowDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface CategoryStatDao {
    /**
     * 分页查询全量品类统计数据（无日期筛选）
     * @param page 分页对象
     * @return 全量分页统计结果
     */
    IPage<CategoryStatDTO> selectAllCategoryStat(IPage<CategoryStatDTO> page);
    //条件查询（时间+品类）
    IPage<CategoryStatDTO> selectCategoryStatByCondition(
            @Param("page") IPage<CategoryStatDTO> page,
            @Param("condition") Map<String, Object> condition
    );
    //查询品类某年每日流水（带分页）
    List<DailyFlowDTO> selectMonthDailyFlow(@Param("condition") Map<String, Object> condition);
    //查询品类某年12个月流水（带分页）
    List<MonthlyFlowDTO> selectYearMonthlyFlow(@Param("condition") Map<String, Object> condition);
    //查询品类某几年流水（带分页）
    List<AnnualMultiYearFlowDTO> selectMultiYearFlow(@Param("condition") Map<String, Object> condition);
    //查询品类某天流水（单条汇总）
    DailyFlowDTO selectCategoryDaySingleFlow(@Param("condition") Map<String, Object> condition);
    /**
     * 查询子类的顶级父类名称（用于归属校验）
     */
    String selectTopParentName(@Param("childGoodsTypeId") Integer childGoodsTypeId);
}
