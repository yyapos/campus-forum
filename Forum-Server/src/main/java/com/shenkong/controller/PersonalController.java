package com.shenkong.controller;

import com.shenkong.dto.WxDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.service.IWeixinService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @Author 写你的名字
 * @Date 2025/12/15 下午3:20 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/personal")
public class PersonalController {
    @Autowired
    private IWeixinService weixinService;
    @GetMapping("/myInfo")
    public Result getMyInfo(@RequestParam Integer outUserId){
        Outuser outUser = weixinService.getById(outUserId);
        return Result.success(outUser);
    }
    @PostMapping("/update")
    public Result updatePersonal( WxDTO wxDTO, @RequestParam(value = "avatar",required = false) MultipartFile avatar) throws IOException {
       return weixinService.updatePersonal(wxDTO,avatar);
    }
    @GetMapping("/allSchool")
    public Result getAllSchool(){
        return weixinService.getAllSchool();
    }
    @GetMapping("/money")
    public Result getMoney(@RequestParam Integer outUserId){
        return weixinService.getAllMoney(outUserId);
    }
}
