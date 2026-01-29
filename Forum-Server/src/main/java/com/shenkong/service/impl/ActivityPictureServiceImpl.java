package com.shenkong.service.impl;

import com.shenkong.dao.ActivityPictureDao;
import com.shenkong.entity.ActivityPicture;
import com.shenkong.service.ActivityPictureService;
import com.shenkong.util.Result;
import com.shenkong.util.UploadFileUtil2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 活动图片服务实现类
 */
@Service
public class ActivityPictureServiceImpl implements ActivityPictureService {

    @Autowired
    private ActivityPictureDao activityPictureDao;

    @Autowired
    private UploadFileUtil2 uploadFileUtil2;

    /**
     * 活动图片固定子目录（与工具类初始化目录匹配）
     */
    private static final String ACTIVITY_IMG_SUB_DIR = "activityImg";

    /**
     * 单张活动图片上传
     */
    @Override
    public Result<Integer> uploadPicture(MultipartFile file) {
        try {
            // 调用工具类上传，指定活动图片目录
            String imgAccessUrl = uploadFileUtil2.uploadFile(file, ACTIVITY_IMG_SUB_DIR);

            // 排除空文件、默认头像的无效返回
            if (!StringUtils.hasText(imgAccessUrl) || imgAccessUrl.equals(uploadFileUtil2.getDefaultAvatar())) {
                return Result.error("上传图片为空或格式不合法");
            }

            // 封装实体入库
            ActivityPicture picture = new ActivityPicture();
            picture.setImg(imgAccessUrl);
            picture.setCreateTime(LocalDateTime.now());
            int insert = activityPictureDao.insert(picture);

            if (insert <= 0) {
                // 数据库失败，删除已上传文件
                String fileName = uploadFileUtil2.getFileNameFromUrl(imgAccessUrl);
                uploadFileUtil2.deleteFile(fileName, ACTIVITY_IMG_SUB_DIR);
                return Result.error("图片信息入库失败");
            }

            return Result.success(picture.getPictureId());

        } catch (IllegalArgumentException e) {
            // 文件大小、格式校验异常
            return Result.error(e.getMessage());
        } catch (IOException e) {
            return Result.error("图片保存失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传发生异常");
        }
    }

    /**
     * 批量上传活动图片
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<List<Integer>> batchUploadPicture(List<MultipartFile> files) {
        List<Integer> pictureIds = new ArrayList<>();
        if (files == null || files.isEmpty()) {
            return Result.success(pictureIds);
        }

        // 过滤空文件
        List<MultipartFile> validFiles = files.stream()
                .filter(f -> f != null && !f.isEmpty())
                .collect(Collectors.toList());

        for (MultipartFile file : validFiles) {
            Result<Integer> result = uploadPicture(file);
            if (result.isSuccess() && result.getData() != null) {
                pictureIds.add(result.getData());
            }
        }
        return Result.success(pictureIds);
    }

    /**
     * 关联图片到活动
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> bindPictureToActivity(Integer activityId, List<Integer> pictureIds) {
        if (activityId == null || activityId <= 0) {
            return Result.error("活动ID不合法");
        }
        if (pictureIds == null || pictureIds.isEmpty()) {
            return Result.error("图片ID列表不能为空");
        }

        List<Integer> validIds = pictureIds.stream()
                .filter(id -> id != null && id > 0)
                .collect(Collectors.toList());

        if (validIds.isEmpty()) {
            return Result.error("无有效图片ID");
        }

        int successCount = 0;
        for (Integer picId : validIds) {
            ActivityPicture pic = new ActivityPicture();
            pic.setPictureId(picId);
            pic.setActivityId(activityId);
            int update = activityPictureDao.updateById(pic);
            if (update > 0) {
                successCount++;
            }
        }

        if (successCount == validIds.size()) {
            return Result.success(true);
        }
        return Result.error("成功关联：" + successCount + " 张，总计：" + validIds.size() + " 张");
    }

    /**
     * 按活动ID查询图片URL
     */
    @Override
    public Result<List<String>> getImgUrlsByActivityId(Integer activityId) {
        List<String> imgUrls = new ArrayList<>();
        if (activityId == null || activityId <= 0) {
            return Result.success(imgUrls);
        }

        List<ActivityPicture> pictures = activityPictureDao.selectByActivityId(activityId);
        if (pictures != null && !pictures.isEmpty()) {
            imgUrls = pictures.stream()
                    .map(ActivityPicture::getImg)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());
        }
        return Result.success(imgUrls);
    }

    @Override
    public Result<Integer> insertPicture(ActivityPicture picture) {
        if (picture == null || !StringUtils.hasText(picture.getImg())) {
            return Result.error("图片信息不能为空");
        }
        picture.setCreateTime(LocalDateTime.now());
        return activityPictureDao.insert(picture) > 0
                ? Result.success(picture.getPictureId())
                : Result.error("插入图片记录失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> batchInsertPicture(List<ActivityPicture> pictureList) {
        if (pictureList == null || pictureList.isEmpty()) {
            return Result.success(false);
        }
        pictureList.forEach(pic -> {
            if (pic.getCreateTime() == null) {
                pic.setCreateTime(LocalDateTime.now());
            }
        });
        try {
            activityPictureDao.batchInsert(pictureList);
            return Result.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量插入失败");
        }
    }
}