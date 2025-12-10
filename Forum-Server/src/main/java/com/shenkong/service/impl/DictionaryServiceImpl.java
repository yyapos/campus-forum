package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.DictionaryDao;
import com.shenkong.dto.DictionaryDTO;
import com.shenkong.entity.Dictionary;
import com.shenkong.service.DictionaryService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/9  14:51
 * @Version: 1.0
 */
@Service
public class DictionaryServiceImpl implements DictionaryService {

    @Autowired
    private DictionaryDao dictionaryDao;


    @Override
    public Result<Integer> insertDicitonary(Dictionary dictionary) {
        int insert = this.dictionaryDao.insert(dictionary);
        return Result.success(insert);
    }

    @Override
    public Result<Integer> deleteDictionaryType(Integer[] ids) {
        int i = this.dictionaryDao.deleteDictionaryType(ids);
        return Result.success(i);
    }

    @Override
    public Page<Dictionary> getByCondition(DictionaryDTO dictionaryDTO) {

        Integer pageNum = Optional.ofNullable(dictionaryDTO.getPageNum()).orElse(1);
        Integer pageSize = Optional.ofNullable(dictionaryDTO.getPageSize()).orElse(10);
        Page<Dictionary> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Dictionary> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Dictionary::getPreId, 0);

        if (StringUtils.hasText(dictionaryDTO.getDictionaryName())) {
            queryWrapper.like(Dictionary::getDictionaryName, dictionaryDTO.getDictionaryName());
        }
        if (StringUtils.hasText(dictionaryDTO.getDictionaryTypeName())) {
            queryWrapper.like(Dictionary::getDictionaryName, dictionaryDTO.getDictionaryTypeName());
        }
        if (dictionaryDTO.getStatus() != null && !dictionaryDTO.getStatus().isEmpty()) {
            queryWrapper.eq(Dictionary::getStatus, dictionaryDTO.getStatus());
        }
        queryWrapper.eq(Dictionary::getDelflag, "0");

        Page<Dictionary> parentPage = dictionaryDao.selectPage(page, queryWrapper);
        List<Dictionary> parentList = parentPage.getRecords();
        if (CollectionUtils.isEmpty(parentList)) {
            return parentPage;
        }
        List<Integer> parentIds = parentList.stream()
                .map(Dictionary::getDictionaryId)
                .collect(Collectors.toList());
        LambdaQueryWrapper<Dictionary> childQueryWrapper = new LambdaQueryWrapper<>();
        childQueryWrapper.in(Dictionary::getPreId, parentIds)
                .eq(Dictionary::getDelflag, "0");
        List<Dictionary> childList = dictionaryDao.selectList(childQueryWrapper);
        if (!CollectionUtils.isEmpty(childList)) {
            Map<Integer, List<Dictionary>> childMap = childList.stream()
                    .collect(Collectors.groupingBy(Dictionary::getPreId));
            for (Dictionary parent : parentList) {
                parent.setChildren(childMap.getOrDefault(parent.getDictionaryId(), Collections.emptyList()));
            }
        }

        return parentPage;
    }

    @Override
    public Result<Integer> updateStatus(Dictionary dictionary) {
        LambdaUpdateWrapper<Dictionary> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(dictionary.getDictionaryName()),Dictionary::getDictionaryName,dictionary.getDictionaryName())
                .set(StringUtils.hasText(dictionary.getRemarks()),Dictionary::getRemarks,dictionary.getRemarks())
                .set(StringUtils.hasText(dictionary.getStatus()),Dictionary::getStatus,dictionary.getStatus())
                .set(dictionary.getPreId()!=null,Dictionary::getPreId,dictionary.getPreId())
                .set(dictionary.getDkey()!=null,Dictionary::getDkey,dictionary.getDkey())
                .eq(Dictionary::getDictionaryId,dictionary.getDictionaryId());
        int update = this.dictionaryDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Result<List<Dictionary>> selectHigh() {
        List<Dictionary> dictionaries = this.dictionaryDao.selectHigh();
        return Result.success(dictionaries);
    }

}
