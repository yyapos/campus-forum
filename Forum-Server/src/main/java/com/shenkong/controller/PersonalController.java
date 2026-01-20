package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.SchoolDao;
import com.shenkong.dto.WxDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.entity.Partner;
import com.shenkong.entity.School;
import com.shenkong.service.IWeixinService;
import com.shenkong.util.Result;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author 写你的名字
 * @Date 2025/12/15 下午3:20 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/personal")
public class PersonalController {
    @Autowired
    private SchoolDao schoolDao;
    @Autowired
    private IWeixinService weixinService;
    @GetMapping("/myInfo")
    public Result getMyInfo(@RequestParam Integer outUserId){
        Outuser outUser = weixinService.getById(outUserId);
        Integer schoolId = outUser.getSchoolId();
        School school = schoolDao.selectById(schoolId);
        String schoolName = school.getSchoolName();
        Map<String,Object> myinfo= new HashMap<>();
        myinfo.put("outUser",outUser);
        myinfo.put("schoolName",schoolName);
        return Result.success(myinfo);
    }
    @PostMapping("/update")
    public Result updatePersonal(@RequestBody WxDTO wxDTO) {

       return weixinService.updatePersonal(wxDTO);
    }
    @PostMapping("/upload_avatar")
    public Result uploadAvatar(@RequestParam("outUserId") Integer outUserId,@RequestParam("avatar") MultipartFile avatar) throws IOException {
        return weixinService.uploadAvatar(outUserId,avatar);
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
