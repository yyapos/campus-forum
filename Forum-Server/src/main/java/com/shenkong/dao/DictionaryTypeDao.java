package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.DictionaryDTO;
import com.shenkong.entity.Dictionary;
import com.shenkong.entity.DictionaryType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/1  10:19
 * @Version: 1.0
 */
@Mapper
public interface DictionaryTypeDao extends BaseMapper<DictionaryType>{
        @Select("select dictionaryTypeId from t_dictionary_type where delflag = 0 ")
        List<Integer> selectTypeId();


        @Update("update t_dictionary set delflag = 1 where dictionaryTypeId = #{id}")
        int deleteDictionary(int id);

        @Update("update t_dictionary set status = #{status} where dictionaryTypeId = #{dictionaryTypeId}")
        int updateStatus(DictionaryDTO dictionaryDTO);


}
