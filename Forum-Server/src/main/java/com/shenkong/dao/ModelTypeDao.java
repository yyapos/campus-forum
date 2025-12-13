package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.ModelType;
import org.apache.ibatis.annotations.Mapper;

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
}
