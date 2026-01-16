package com.shenkong.service.impl;

import com.shenkong.dao.ActivityPictureDao;
import com.shenkong.entity.ActivityPicture;
import com.shenkong.service.ActivityPictureService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ActivityPictureServiceImpl implements ActivityPictureService {
    // 复用帖子图片的存储/访问配置
    @Value("${file.upload.base-path}")
    private String uploadPath;
    @Value("${file.upload.access-path}")
    private String accessPath;

    @Autowired
    private ActivityPictureDao activityPictureDao;

    @Override
    public Result<Integer> uploadPicture(MultipartFile file) {
        // 1. 参数校验
        if (file == null || file.isEmpty()) return Result.error("上传的图片不能为空");
        // 2. 格式校验
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename) ||
                (!originalFilename.endsWith(".jpg") && !originalFilename.endsWith(".png") && !originalFilename.endsWith(".jpeg"))) {
            return Result.error("仅支持jpg/png/jpeg格式的图片");
        }
        // 3. 生成唯一文件名
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + suffix;
        // 4. 创建存储目录
        File dir = new File(uploadPath);
        if (!dir.exists() && !dir.mkdirs()) return Result.error("图片存储目录创建失败");
        // 5. 保存文件到本地
        File destFile = new File(uploadPath + newFileName);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("图片保存失败：" + e.getMessage());
        }
        // 6. 插入数据库
        ActivityPicture picture = new ActivityPicture();
        picture.setImg(uploadPath + newFileName);
        picture.setCreateTime(LocalDateTime.now());
        int insert = activityPictureDao.insert(picture);
        if (insert <= 0) {
            if (destFile.exists()) destFile.delete(); // 回滚文件
            return Result.error("图片信息保存到数据库失败");
        }
        // 7. 返回自增图片ID
        return Result.success(activityPictureDao.getLastInsertId());
    }

    @Override
    public Result<List<Integer>> batchUploadPicture(List<MultipartFile> files) {
        List<Integer> pictureIds = new ArrayList<>();
        if (files == null || files.isEmpty()) return Result.success(pictureIds);
        for (MultipartFile file : files) {
            Result<Integer> uploadResult = uploadPicture(file);
            if (uploadResult.isSuccess() && uploadResult.getData() != null) {
                pictureIds.add(uploadResult.getData());
            } else {
                System.out.println("图片上传失败：" + (uploadResult.getMsg() != null ? uploadResult.getMsg() : "未知错误"));
            }
        }
        return Result.success(pictureIds);
    }

    @Override
    public Result<Boolean> bindPictureToActivity(Integer activityId, List<Integer> pictureIds) {
        if (activityId == null || pictureIds == null || pictureIds.isEmpty()) {
            return Result.error("活动ID和图片ID列表不能为空");
        }
        int update = activityPictureDao.batchUpdateActivityId(activityId, pictureIds);
        return update > 0 ? Result.success(true) : Result.error("图片关联失败");
    }

    @Override
    public Result<List<String>> getImgUrlsByActivityId(Integer activityId) {
        List<String> imgUrls = new ArrayList<>();
        if (activityId == null) return Result.success(imgUrls);
        List<ActivityPicture> pictures = activityPictureDao.selectByActivityId(activityId);
        if (pictures != null && !pictures.isEmpty()) {
            for (ActivityPicture picture : pictures) {
                if (StringUtils.hasText(picture.getImg())) {
                    // 拼接前端可访问的URL
                    String fileName = picture.getImg().substring(picture.getImg().lastIndexOf("/") + 1);
                    imgUrls.add("http://localhost:8080" + accessPath + "/" + fileName);
                }
            }
        }
        return Result.success(imgUrls);
    }
}