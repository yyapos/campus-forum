package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.DictionaryDao;
import com.shenkong.dao.DictionaryTypeDao;
import com.shenkong.dto.DictionaryDTO;
import com.shenkong.entity.Dictionary;
import com.shenkong.entity.DictionaryType;
import com.shenkong.service.DictionaryService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/1  10:21
 * @Version: 1.0
 */
@Service
public class DictionaryServiceImpl implements DictionaryService {
    @Autowired
    private DictionaryTypeDao dictionaryTypeDao;

    @Autowired
    private DictionaryDao dictionaryDao;

//    @Override
//    public Result<IPage<DictionaryType>> getAllDictionaryType(int pageNum, int pageSize) {
//        Page<DictionaryType> page = new Page<>(pageNum,pageSize);
//        LambdaQueryWrapper<DictionaryType> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//        lambdaQueryWrapper.eq(DictionaryType::getDelflag,"0");
//        Page<DictionaryType> dictionaryTypePage = this.dictionaryDao.selectPage(page, lambdaQueryWrapper);
//        return Result.success(dictionaryTypePage);
//    }

    /**
     * 新增字典
     * @param dictionaryDTO
     * @return
     */
    @Override
    public Result<Integer> insertDicitonary(DictionaryDTO dictionaryDTO) {
        List<Integer> dictionaryIds = this.dictionaryTypeDao.selectTypeId();
        if (!dictionaryIds.contains(dictionaryDTO.getDictionaryTypeId())){
            DictionaryType dictionarytype = new DictionaryType();
            BeanUtils.copyProperties(dictionaryDTO,dictionarytype);
            dictionarytype.setDictionaryTypeName(dictionaryDTO.getDictionaryName());
            System.out.println(dictionarytype);
            return Result.success(this.dictionaryTypeDao.insert(dictionarytype)) ;
        }
        else{
            Dictionary dictionary = new Dictionary();
            BeanUtils.copyProperties(dictionaryDTO,dictionary);
            return Result.success(this.dictionaryDao.insert(dictionary)) ;
        }
    }

    /**
     * 查询所有字典
     * @param
     * @return
     */
    @Override
    public Result<IPage<DictionaryType>> getAllDictionaryType(int pageNum, int pageSize) {
        Page<DictionaryType> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<DictionaryType> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(DictionaryType::getDelflag, "0");
        Page<DictionaryType> dictionaryTypePage = this.dictionaryTypeDao.selectPage(page, lambdaQueryWrapper);

        // 查询子字典
        List<Integer> typeIds = dictionaryTypePage.getRecords().stream()
                .map(DictionaryType::getDictionaryTypeId)
                .collect(Collectors.toList());

        if (!typeIds.isEmpty()) {
            LambdaQueryWrapper<Dictionary> dictWrapper = new LambdaQueryWrapper<>();
            dictWrapper.in(Dictionary::getDictionaryTypeId, typeIds)
                    .eq(Dictionary::getDelflag, "0");
            List<Dictionary> dictionaries = dictionaryDao.selectList(dictWrapper);

            // 按字典类型ID分组子字典对象
            Map<Integer, List<Dictionary>> typeIdToChildren = dictionaries.stream()
                    .collect(Collectors.groupingBy(Dictionary::getDictionaryTypeId));

            // 将子字典对象数组设置到对应的字典类型中
            dictionaryTypePage.getRecords().forEach(type -> {
                List<Dictionary> childList = typeIdToChildren.getOrDefault(type.getDictionaryTypeId(), Collections.emptyList());
                type.setChildren(childList.toArray(new Dictionary[0]));
            });
        }

        return Result.success(dictionaryTypePage);
    }





    @Override
    public Result<Integer> deleteDictionary(int id) {
        LambdaUpdateWrapper<Dictionary> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Dictionary::getDelflag,"1")
                .eq(Dictionary::getDictionaryId,id);
        int update = this.dictionaryDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Result<Integer> deleteDictionaryType(int id) {
        LambdaUpdateWrapper<DictionaryType> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(DictionaryType::getDelflag,"1")
                .eq(DictionaryType::getDictionaryTypeId,id);
        int update = this.dictionaryTypeDao.update(lambdaUpdateWrapper);
        this.dictionaryTypeDao.deleteDictionary(id);
        return Result.success(update);
    }

    @Override
    public Result<IPage<?>> getByCondition(DictionaryDTO dictionaryDTO,int pageNum, int pageSize) {
        Page<DictionaryType> page1 = new Page<>(pageNum,pageSize);
        Page<Dictionary> page2 = new Page<>(pageNum,pageSize);
        if (!dictionaryDTO.getDictionaryName().equals("")&&dictionaryDTO.getDictionaryName()!=null){
            LambdaQueryWrapper<Dictionary> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(Dictionary::getDictionaryName,dictionaryDTO.getDictionaryName());
            if (dictionaryDTO.getStatus()!=null&&!dictionaryDTO.getStatus().equals("")){
                lambdaQueryWrapper.eq(Dictionary::getStatus,dictionaryDTO.getStatus());
            }
            Page<Dictionary> dictionaryPage = this.dictionaryDao.selectPage(page2, lambdaQueryWrapper);
            return Result.success(dictionaryPage);
        }
        else{
            LambdaQueryWrapper<DictionaryType> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(DictionaryType::getDelflag, "0")
                    .like(DictionaryType::getDictionaryTypeName,dictionaryDTO.getDictionaryName());
            Page<DictionaryType> dictionaryTypePage = this.dictionaryTypeDao.selectPage(page1, lambdaQueryWrapper);

            // 查询子字典
            List<Integer> typeIds = dictionaryTypePage.getRecords().stream()
                    .map(DictionaryType::getDictionaryTypeId)
                    .collect(Collectors.toList());

            if (!typeIds.isEmpty()) {
                LambdaQueryWrapper<Dictionary> dictWrapper = new LambdaQueryWrapper<>();
                dictWrapper.in(Dictionary::getDictionaryTypeId, typeIds)
                        .eq(Dictionary::getDelflag, "0");
                List<Dictionary> dictionaries = dictionaryDao.selectList(dictWrapper);

                // 按字典类型ID分组子字典对象
                Map<Integer, List<Dictionary>> typeIdToChildren = dictionaries.stream()
                        .collect(Collectors.groupingBy(Dictionary::getDictionaryTypeId));

                // 将子字典对象数组设置到对应的字典类型中
                dictionaryTypePage.getRecords().forEach(type -> {
                    List<Dictionary> childList = typeIdToChildren.getOrDefault(type.getDictionaryTypeId(), Collections.emptyList());
                    type.setChildren(childList.toArray(new Dictionary[0]));
                });
            }
            return Result.success(dictionaryTypePage);
        }

    }

    @Override
    public Result<Integer> updateDictionary(Dictionary dictionary) {
        LambdaUpdateWrapper<Dictionary> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Dictionary::getStatus,dictionary.getStatus())
                .eq(Dictionary::getDictionaryId,dictionary.getDictionaryId());
        int update = this.dictionaryDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Result<Integer> updateDictionaryType(DictionaryDTO dictionaryDTO) {
        LambdaUpdateWrapper<DictionaryType> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(DictionaryType::getStatus,dictionaryDTO.getStatus())
                .eq(DictionaryType::getDictionaryTypeId,dictionaryDTO.getDictionaryTypeId());
        int update = this.dictionaryTypeDao.update(lambdaUpdateWrapper);
        this.dictionaryTypeDao.updateStatus(dictionaryDTO);
        return Result.success(update);
    }

}
