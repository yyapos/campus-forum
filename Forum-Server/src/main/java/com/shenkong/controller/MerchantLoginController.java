package com.shenkong.controller;

import com.shenkong.dto.MLDTD;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.service.MLService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 上午11:16 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/entry")
public class MerchantLoginController {
    @Autowired
    private MLService mlService;
    @PostMapping("/in")
    public Result login(@RequestBody MLDTD mldtd){
        return mlService.login(mldtd);
    }
    @PostMapping("/out")
    public Result logout(){
        return mlService.logout();
    }
    @PostMapping("/register")
    public Result register(@RequestBody MLDTD mldtd){
        return mlService.register(mldtd);
    }

}
