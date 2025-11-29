package com.shenkong.controller;

import com.shenkong.util.Result;
import com.shenkong.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.shenkong.service.UserLoginService;

/**
 * @Author 写你的名字
 * @Date 2025/11/28 上午11:26 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("user")
public class LoginController {
    @Autowired
    private UserLoginService userLoginService;
    @PostMapping("/login")
    public Result login( @RequestBody User user)
    {
        return userLoginService.login(user);
    }
    @PostMapping("/logout")
    public Result logout(){
        return userLoginService.logout();
    }
}
