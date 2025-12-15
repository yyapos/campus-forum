//package com.shenkong.controller;
//
//import com.shenkong.dto.WxDTO;
//import com.shenkong.service.IWeixinService;
//import com.shenkong.util.Result;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
///**
// * @Author 写你的名字
// * @Date 2025/12/15 下午3:20 （可以根据需要修改）
// * @Version 1.0 （版本号）
// */
//@RestController
//@RequestMapping("/personal")
//public class PersonalController {
//    @Autowired
//    private IWeixinService weixinService;
//    @PutMapping("/update")
//    public Result updatePersonal(@RequestPart(value = "personal",required = false) WxDTO wxDTO, @RequestPart(value = "avatar",required = false) MultipartFile avatar){
//        weixinService.updatePersonal(wxDTO,avatar);
//    }
//}
