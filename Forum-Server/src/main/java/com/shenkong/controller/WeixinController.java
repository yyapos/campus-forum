package com.shenkong.controller;

import com.shenkong.dto.WXAuth;
import com.shenkong.service.IWeixinService;
import com.shenkong.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author 写你的名字
 * @Date 2025/12/12 下午2:55 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Slf4j
@RestController
@RequestMapping("/wx")
public class WeixinController {
    @Autowired
    private IWeixinService weixinService;
    @GetMapping("/sessionId/{code}")
    public String getSessionId(@PathVariable("code")String code){
        return weixinService.getSessionId(code);
    }
    @PostMapping("/login")
    public Result authLogin(@RequestBody WXAuth wxAuth){
        Result result = weixinService.authLogin(wxAuth);
        log.info("{}",result);
        return result;
    }
}
