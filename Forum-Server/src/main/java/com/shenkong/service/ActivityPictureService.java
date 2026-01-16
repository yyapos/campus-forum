package com.shenkong.service;

import com.shenkong.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface ActivityPictureService {
    // 上传单张活动图片
    Result<Integer> uploadPicture(MultipartFile file);
    // 批量上传活动图片
    Result<List<Integer>> batchUploadPicture(List<MultipartFile> files);
    // 关联图片到活动
    Result<Boolean> bindPictureToActivity(Integer activityId, List<Integer> pictureIds);
    // 根据活动ID查询图片URL列表
    Result<List<String>> getImgUrlsByActivityId(Integer activityId);
}