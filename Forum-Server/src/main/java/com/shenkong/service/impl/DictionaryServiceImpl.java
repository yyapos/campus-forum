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
import org.springframework.util.StringUtils;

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
    public Result<Integer> deleteDictionaryType(Integer[] ids) {
        //TODO
        this.dictionaryTypeDao.deleteType(ids);
        this.dictionaryTypeDao.deleteDictionary(ids);
        return Result.success();
    }


    @Override
    public Result<IPage<?>> getByCondition(DictionaryDTO dictionaryDTO, int pageNum, int pageSize) {
        Page<DictionaryType> dictionaryTypePage = new Page<>(pageNum, pageSize);

        String dictName = dictionaryDTO.getDictionaryName();
        String dictTypeName = dictionaryDTO.getDictionaryTypeName();
        String dictStatus = dictionaryDTO.getStatus();


        LambdaQueryWrapper<Dictionary> childDictWrapper = new LambdaQueryWrapper<>();
        childDictWrapper.eq(Dictionary::getDelflag, "0"); // 子字典未删除


        if (StringUtils.hasText(dictName)) {
            childDictWrapper.like(Dictionary::getDictionaryName, dictName);
        }
        if (StringUtils.hasText(dictStatus)) {
            childDictWrapper.eq(Dictionary::getStatus, dictStatus);
        }

        List<Dictionary> matchDicts = dictionaryDao.selectList(childDictWrapper);
        if (matchDicts.isEmpty()) {
            dictionaryTypePage.setRecords(Collections.emptyList());
            dictionaryTypePage.setTotal(0);
            return Result.success(dictionaryTypePage);
        }

        List<Integer> matchTypeIds = matchDicts.stream()
                .map(Dictionary::getDictionaryTypeId)
                .distinct()
                .collect(Collectors.toList());
        LambdaQueryWrapper<DictionaryType> typeWrapper = new LambdaQueryWrapper<>();
        typeWrapper.eq(DictionaryType::getDelflag, "0")
                .in(DictionaryType::getDictionaryTypeId, matchTypeIds); // 仅查子字典关联的类型

        if (StringUtils.hasText(dictTypeName)) {
            typeWrapper.like(DictionaryType::getDictionaryTypeName, dictTypeName);
        }
        if (StringUtils.hasText(dictStatus)) {
            typeWrapper.eq(DictionaryType::getStatus, dictStatus);
        }

        dictionaryTypePage = dictionaryTypeDao.selectPage(dictionaryTypePage, typeWrapper);


        if (dictionaryTypePage.getRecords() != null && !dictionaryTypePage.getRecords().isEmpty()) {
            // 按类型ID分组子字典（仅保留匹配的子字典）
            Map<Integer, List<Dictionary>> typeIdToChildren = matchDicts.stream()
                    .collect(Collectors.groupingBy(Dictionary::getDictionaryTypeId));

            // 为每个类型填充子字典（仅填充匹配的子字典，无则为空数组）
            dictionaryTypePage.getRecords().forEach(type -> {
                List<Dictionary> childList = typeIdToChildren.getOrDefault(type.getDictionaryTypeId(), Collections.emptyList());
                type.setChildren(childList.toArray(new Dictionary[0]));
            });

            List<DictionaryType> validTypes = dictionaryTypePage.getRecords().stream()
                    .filter(type -> type.getChildren() != null && type.getChildren().length > 0)
                    .collect(Collectors.toList());

            if (validTypes.isEmpty()) {
                dictionaryTypePage.setRecords(Collections.emptyList());
                dictionaryTypePage.setTotal(0);
            } else {
                dictionaryTypePage.setRecords(validTypes);
                dictionaryTypePage.setTotal(validTypes.size());
            }
        } else {
            dictionaryTypePage.setRecords(Collections.emptyList());
            dictionaryTypePage.setTotal(0);
        }
        return Result.success(dictionaryTypePage);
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
