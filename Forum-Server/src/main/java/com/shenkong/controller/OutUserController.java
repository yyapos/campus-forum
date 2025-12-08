package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Outuser;
import com.shenkong.service.OutUserService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午2:07 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/outuser")
public class OutUserController{
    @Autowired
    private OutUserService outUserService;
    @GetMapping("/list")
    public Result getOutUserList(@RequestParam Integer pageIndex,@RequestParam Integer pageSize){
        Result<IPage<Outuser>> list = outUserService.getList(pageIndex, pageSize);
        return list;
    }
}
