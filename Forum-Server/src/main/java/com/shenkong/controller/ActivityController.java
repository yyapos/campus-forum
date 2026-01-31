package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Activity;
import com.shenkong.service.ActivityPictureService;
import com.shenkong.service.ActivityService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/activity")
public class ActivityController {
    @Autowired
    private ActivityService activityService;
    @Autowired
    private ActivityPictureService activityPictureService;

    // 批量上传活动图片接口（和帖子的/batchUpload逻辑一致）
    @PostMapping("/batchUploadPicture")
    public Result<List<Integer>> batchUploadPicture(@RequestParam("files") List<MultipartFile> files) throws IOException {
        return activityPictureService.batchUploadPicture(files);
    }

    // 原有接口（保持不变）
    @PostMapping("/addActivity")
    public Result<Integer> addActivity(@RequestBody Activity activity){
        return this.activityService.addActivity(activity);
    }

    @GetMapping("/showAllActivity")
    public Result<IPage<Activity>>  showAllActivity(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer outUserId
    ){
        return this.activityService.showAllActivity(pageNum, pageSize,outUserId);
    }

    @GetMapping("/showAdminActivity")
    public Result<Map<String, Object>>  showAdminActivity(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ){
        return this.activityService.showAdminActivity(pageNum, pageSize);
    }

    @GetMapping("/showMyActivity")
    public Result<Object>  showMyActivity(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer outUserId
    ){
        return this.activityService.showMyActivity(pageNum, pageSize,outUserId);
    }

    @RequestMapping("showMyCreatedActivity")
    public Result<Object> showMyCreatedActivity(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false,defaultValue = "1") Integer outUserId
    ){
        return this.activityService.showMyCreatedActivity(pageNum, pageSize,outUserId);
    }

    @PostMapping("/updateActivity")
    public Result<Integer> updateActivity(@RequestBody Activity activity){
        return this.activityService.updateActivity(activity);
    }

    @GetMapping("/selectOneActivity")
    public Result<Activity> selectOneActivity(@RequestParam Integer id,@RequestParam(required = false,defaultValue = "1") Integer outUserId){
        return this.activityService.selectOneActivity(id,outUserId);
    }
}