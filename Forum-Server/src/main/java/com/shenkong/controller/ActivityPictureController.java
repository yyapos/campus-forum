package com.shenkong.controller;

import com.shenkong.service.ActivityPictureService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 活动图片上传控制器
 */
@RestController
@RequestMapping("/activityPicture")
public class ActivityPictureController {

    @Autowired
    private ActivityPictureService activityPictureService;

    /**
     * 上传单张活动图片
     */
    @PostMapping("/upload")
    public Result<Integer> uploadActivityPicture(@RequestParam("file") MultipartFile file) {
        return activityPictureService.uploadPicture(file);
    }

    /**
     * 批量上传活动图片
     */
    @PostMapping("/batchUpload")
    public Result<List<Integer>> batchUploadActivityPicture(@RequestParam("files") List<MultipartFile> files) {
        return activityPictureService.batchUploadPicture(files);
    }

    /**
     * 关联活动图片到具体活动
     */
    @PostMapping("/bindToActivity")
    public Result<Boolean> bindPictureToActivity(
            @RequestParam("activityId") Integer activityId,
            @RequestParam("pictureIds") List<Integer> pictureIds) {
        return activityPictureService.bindPictureToActivity(activityId, pictureIds);
    }

    /**
     * 根据活动ID查询图片URL列表
     */
    @PostMapping("/getByActivityId")
    public Result<List<String>> getImgUrlsByActivityId(@RequestParam("activityId") Integer activityId) {
        return activityPictureService.getImgUrlsByActivityId(activityId);
    }
}