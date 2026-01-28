package com.shenkong.service;

import com.shenkong.entity.ActivityPicture;
import com.shenkong.util.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 活动图片服务层（纯自定义接口，无IService依赖）
 */
public interface ActivityPictureService {
    /**
     * 上传单张活动图片（返回图片ID）
     */
    Result<Integer> uploadPicture(MultipartFile file);

    /**
     * 批量上传活动图片（返回图片ID列表）
     */
    Result<List<Integer>> batchUploadPicture(List<MultipartFile> files);

    /**
     * 关联图片到活动
     */
    Result<Boolean> bindPictureToActivity(Integer activityId, List<Integer> pictureIds);

    /**
     * 根据活动ID查询图片URL列表
     */
    Result<List<String>> getImgUrlsByActivityId(Integer activityId);

    /**
     * 插入单张图片记录（内部调用）
     */
    Result<Integer> insertPicture(ActivityPicture picture);

    /**
     * 批量插入图片记录（内部调用）
     */
    Result<Boolean> batchInsertPicture(List<ActivityPicture> pictureList);
}