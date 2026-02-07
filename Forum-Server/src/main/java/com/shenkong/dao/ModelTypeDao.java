package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.ModelType;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/11  16:17
 * @Version: 1.0
 */
@Mapper
public interface ModelTypeDao extends BaseMapper<ModelType> {
    int insertModelType(Integer modelTypeId,List<Integer> ids);

    @Select("SELECT modelId FROM t_modeltypeandmodel WHERE modelTypeId = #{modelTypeId}")
    List<Integer> getModelIdsByModelTypeId(@Param("modelTypeId") Integer modelTypeId);

    // 新增：删除modelTypeId对应的中间关联数据
    @Delete("DELETE FROM t_modeltypeandmodel WHERE modelTypeId = #{modelTypeId}")
    void deleteModelTypeByModelTypeId(@Param("modelTypeId") Integer modelTypeId);
}
