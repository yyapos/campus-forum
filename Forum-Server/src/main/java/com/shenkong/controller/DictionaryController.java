package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.DictionaryDTO;
import com.shenkong.entity.Dictionary;
import com.shenkong.entity.DictionaryType;
import com.shenkong.service.DictionaryService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/1  11:33
 * @Version: 1.0
 */
@RestController
@RequestMapping("/dictionary")
public class DictionaryController {
    @Autowired
    private DictionaryService dictionaryService;

    /**
     * 查询所有的字典
     * @param pageNum
     * @param pageSize
     * @return
     */
    @RequestMapping("/getAllDictionary")
    public Result<IPage<DictionaryType>> getAllDictionary(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ){
        return this.dictionaryService.getAllDictionaryType(pageNum, pageSize);
    }

    /**
     * 新增字典
     */

    @RequestMapping("/insertDictionary")
    public Result<Integer> insertDictionary(@RequestBody DictionaryDTO dictionaryDTO){
        this.dictionaryService.insertDicitonary(dictionaryDTO);
        return Result.success();
    }

    /**
     * 删除字典
     */
    @RequestMapping("/deleteDictionary")
    public Result<Integer> deleteDictionary(@RequestParam int id){
        return this.dictionaryService.deleteDictionary(id);
    }

    /**
     * 删除字典类型
     */
    @RequestMapping("/deleteDictionaryType")
    public Result<Integer> deleteDictionaryType(@RequestBody Integer[] ids){
        return this.dictionaryService.deleteDictionaryType(ids);
    }

    /**
     * 条件查询
     */
    @RequestMapping("/getByCondition")
    public Result<IPage<?>> getByCondition(@RequestBody DictionaryDTO dictionaryDTO,
                                          @RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "10") int pageSize){
        return this.dictionaryService.getByCondition(dictionaryDTO, pageNum, pageSize);

    }

    @RequestMapping("/updateStatus")
    public Result<Integer> updateStatus(@RequestBody Dictionary dictionary){
        return this.dictionaryService.updateDictionary(dictionary);
    }

    @RequestMapping("/updateTypeStatus")
    public Result<Integer> updateTypeStatus(@RequestBody DictionaryDTO dictionaryDTO){
        return this.dictionaryService.updateDictionaryType(dictionaryDTO);
    }

}
