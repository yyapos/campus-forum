package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.vo.PageResult;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OutUserDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.service.OutUserService;
import com.shenkong.util.Result;
import com.shenkong.vo.OutuserVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    public Result getOutUserList(@RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,@RequestParam(value = "pageSize",defaultValue = "5") Integer pageSize){
       return outUserService.getList(pageIndex, pageSize);

    }

    @PostMapping("/query")
    public Result queryOutuser(@RequestBody OutUserDTO outuser){
        return outUserService.queryOutUser(outuser);
    }
    @PostMapping("/queryById")
    public Result queryId(@RequestParam Integer outUserId){
        LambdaQueryWrapper<Outuser> outUser = new LambdaQueryWrapper<>();
        outUser.eq(Outuser::getIsBlack,"0").eq(Outuser::getOutUserId,outUserId);
        Outuser one = outUserService.getOne(outUser);
        return Result.success(one);
    }
    @PutMapping("/update")
    public Result updateOutuser(@RequestBody Outuser outuser){
        return outUserService.updateOutuser(outuser);
    }
    @GetMapping("/blacklist")
    public Result getBlackList(@RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,@RequestParam(value = "pageSize",defaultValue = "5") Integer pageSize){
        return outUserService.getBlackUser(pageIndex,pageSize);
    }
    @PutMapping("/updateblack")
    public Result updateBlack(@RequestBody Outuser outuser){
        return outUserService.updateBlack(outuser);
    }
    @PostMapping("/queryblack")
    public Result queryBlack(@RequestBody OutUserDTO outuser){
        return outUserService.queryBlackUser(outuser);
    }
}
