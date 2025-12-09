package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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

    Result<Integer> insertDicitonary(Dictionary dictionary);


    Result<Integer> deleteDictionaryType(Integer[] ids);

    Page<Dictionary> getByCondition(DictionaryDTO dictionaryDTO);

    Result<Integer> updateStatus(Dictionary dictionary);

    Result<List<Dictionary>> selectHigh();
}
