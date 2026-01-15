package com.shenkong.controller;

import com.shenkong.entity.Merchant;
import com.shenkong.service.MerchantService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 下午5:39 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/mpersonal")
public class MPersonalController {
    @Autowired
    private MerchantService merchantService;
    @GetMapping("/info")
    public Result getMyInfo(){
        return merchantService.getMyinfo();
    }

}
