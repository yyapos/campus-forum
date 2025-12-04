package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.DictionaryDTO;
import com.shenkong.entity.Dictionary;
import com.shenkong.entity.DictionaryType;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/1  10:21
 * @Version: 1.0
 */
@Service
public interface DictionaryService{

    Result<Integer> insertDicitonary(DictionaryDTO dictionaryDTO);

    Result<IPage<DictionaryType>> getAllDictionaryType(int PageNum,int pageSize);

    Result<Integer> deleteDictionary(int id);

    Result<Integer> deleteDictionaryType(Integer[] ids);

    Result<IPage<?>> getByCondition(DictionaryDTO dictionaryDTO,int pageNum, int pageSize);

    Result<Integer> updateDictionary(Dictionary dictionary);

    Result<Integer> updateDictionaryType(DictionaryDTO dictionaryDTO);
}
