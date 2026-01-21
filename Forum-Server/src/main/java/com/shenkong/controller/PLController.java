package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.MLDao;
import com.shenkong.dao.PLDao;
import com.shenkong.dto.PInfoDTO;
import com.shenkong.dto.PLDTO;
import com.shenkong.entity.Partner;
import com.shenkong.service.PLService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @Author 写你的名字
 * @Date 2026/1/19 上午11:20 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/app/partner")
public class PLController {
    @Autowired
    private PLDao plDao;
    @Autowired
    private PLService plService;
    @PostMapping("/login")
    public Result Login(@RequestBody PLDTO pldto){
        return plService.login(pldto);

    }
    @PostMapping("/logout")
    public Result Logout(){
        return plService.logout();
    }
    @PostMapping("/register")
    public Result register(@RequestBody PLDTO pldto){
        return plService.register(pldto);
    }
    @PostMapping("/be_partner")
    public Result bePartner(@RequestBody Partner partner){
        return  plService.bePartner(partner);
    }

    @PostMapping("/upload")
    public Result avatar(@RequestParam("partnerId") Integer partnerId,@RequestParam(value = "avatar") MultipartFile avatar) throws IOException {
        return plService.uploadavatar(partnerId,avatar);
    }

    @GetMapping("/personal")
    public Result PartnerPersonInfo(@RequestParam Integer partnerId){
        return plService.getMyInfo(partnerId);
    }
    @PostMapping("/update")
    public Result update(@RequestBody PInfoDTO pInfoDTO){
        return plService.updateMyInfo(pInfoDTO);
    }
    @PostMapping("/update_avatar")
    public Result updateAvatar(@RequestParam(value = "partnerId") Integer partnerId,@RequestParam(value = "avatar",required = false) MultipartFile avatar) throws IOException {
        return plService.updateAvatar(partnerId,avatar);
    }
    @GetMapping("/todat_new")
    public Result newPartner(@RequestParam("partnerId") Integer partnerId){
       return plService.getNewPartner(partnerId);
    }
    @GetMapping("/myNotice")
    public Result myNotice(@RequestParam("partnerId") Integer partnerId){
        return plService.getMyNotice(partnerId);
    }
}
