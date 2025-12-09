package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.CategoryStatDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CategoryStatDao {
    /**
     * 分页查询全量品类统计数据（无日期筛选）
     * @param page 分页对象
     * @return 全量分页统计结果
     */
    IPage<CategoryStatDTO> selectAllCategoryStat(IPage<CategoryStatDTO> page);
}
