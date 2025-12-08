package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Outuser;
import com.shenkong.service.OutUserService;
import com.shenkong.util.Result;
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
    public Result getOutUserList(@RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,@RequestParam(value = "pageIndex",defaultValue = "5") Integer pageSize){
        Result<IPage<Outuser>> list = outUserService.getList(pageIndex, pageSize);
        return list;
    }

    @PostMapping("/query")
    public Result queryOutuser(@RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,@RequestParam(value = "pageIndex",defaultValue = "5") Integer pageSize,@RequestBody Outuser outuser){
        return outUserService.queryOutUser(pageIndex,pageSize,outuser);
    }
    @PutMapping("/update")
    public Result updateOutuser(@RequestBody Outuser outuser){
        return outUserService.updateOutuser(outuser);
    }
    @GetMapping("/blacklist")
    public Result getBlackList(@RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,@RequestParam(value = "pageIndex",defaultValue = "5") Integer pageSize){
        return outUserService.getBlackUser(pageIndex,pageSize);
    }
    @PutMapping("/updateblack")
    public Result updateBlack(@RequestBody Outuser outuser){
        return outUserService.updateBlack(outuser);
    }
    @PostMapping("/queryblack")
    public Result queryBlack(@RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,@RequestParam(value = "pageIndex",defaultValue = "5") Integer pageSize,@RequestBody Outuser outuser){
        return outUserService.queryBlackUser(pageIndex,pageSize,outuser);
    }
}
