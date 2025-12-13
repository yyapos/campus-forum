package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.DictionaryDTO;
import com.shenkong.entity.Dictionary;
import com.shenkong.util.Result;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/1  11:54
 * @Version: 1.0
 */
@Mapper
public interface DictionaryDao extends BaseMapper<Dictionary> {
    List<Dictionary> getAllDictionary(DictionaryDTO dictionaryDTO);

    List<Dictionary> getByPreId(Integer id);

    int deleteDictionaryType(Integer[] ids);

    @Select("select * from t_dictionary where preId = 0 and delflag=0")
    List<Dictionary> selectHigh();

}
