package com.shenkong.service;

import com.shenkong.entity.PostPicture;
import com.shenkong.util.Result;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 帖子图片服务层（纯自定义接口，无IService依赖）
 */
public interface PostPictureService {
    /**
     * 上传单张图片（返回图片ID）
     */
    Result<Integer> uploadPicture(MultipartFile file);

    /**
     * 批量上传图片（返回图片ID列表）
     */
    Result<List<Integer>> batchUploadPicture(List<MultipartFile> files);

    /**
     * 关联图片到帖子
     */
    Result<Boolean> bindPictureToPost(Integer postId, List<Integer> pictureIds);

    /**
     * 根据帖子ID查询图片URL列表
     */
    Result<List<String>> getImgUrlsByPostId(Integer postId);

    /**
     * 插入单张图片记录（内部调用）
     */
    Result<Integer> insertPicture(PostPicture picture);

    /**
     * 批量插入图片记录（内部调用）
     */
    Result<Boolean> batchInsertPicture(List<PostPicture> pictureList);
}