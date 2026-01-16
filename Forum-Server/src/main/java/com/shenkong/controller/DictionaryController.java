package com.shenkong.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.DictionaryDTO;
import com.shenkong.entity.Dictionary;
import com.shenkong.service.DictionaryService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/9  15:07
 * @Version: 1.0
 */
@RestController
@RequestMapping("/dictionary")
public class DictionaryController {

    @Autowired
    private DictionaryService dictionaryService;

    @RequestMapping("/insertDicitonary")
    public Result<Integer> insertDicitonary(@RequestBody Dictionary dictionary){
        Result<Integer> result = this.dictionaryService.insertDicitonary(dictionary);
        return result;
    }

    @PostMapping("/deleteDictionaryType")
    public Result<Integer> deleteDictionaryType(@RequestBody  Integer[] ids){
        System.out.println(ids);
        Result<Integer> result = this.dictionaryService.deleteDictionaryType(ids);
        return result;
    }


    @RequestMapping("/getByCondition")
    public Result<Page<Dictionary>> getByCondition(@RequestBody DictionaryDTO dictionaryDTO){
        Page<Dictionary> byCondition = this.dictionaryService.getByCondition(dictionaryDTO);
        return Result.success(byCondition);
    }

    @RequestMapping("/updateStatus")
    public Result<Integer> updateStatus(@RequestBody Dictionary dictionary){
        Result<Integer> result = this.dictionaryService.updateStatus(dictionary);
        return result;
    }

    @RequestMapping("/selectHigh")
    public Result<List<Dictionary>> selectHigh(){
        Result<List<Dictionary>> listResult = this.dictionaryService.selectHigh();
        return listResult;
    }


}
