package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Dictionary;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/1  11:54
 * @Version: 1.0
 */
@Mapper
public interface DictionaryDao extends BaseMapper<Dictionary> {

}
