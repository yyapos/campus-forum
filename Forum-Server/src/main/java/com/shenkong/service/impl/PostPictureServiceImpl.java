package com.shenkong.service.impl;

import com.shenkong.dao.PostPictureDao;
import com.shenkong.entity.PostPicture;
import com.shenkong.service.PostPictureService;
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

@Service
public class PostPictureServiceImpl implements PostPictureService {

    @Autowired
    private PostPictureDao postPictureDao;

    @Autowired
    private UploadFileUtil2 uploadFileUtil2;

    /**
     * 帖子图片固定子目录，和工具类初始化的目录一致
     */
    private static final String POST_IMG_SUB_DIR = "postImg";

    /**
     * 单张图片上传
     */
    @Override
    public Result<Integer> uploadPicture(MultipartFile file) {
        try {
            // 调用工具类上传，指定帖子图片目录
            String imgAccessUrl = uploadFileUtil2.uploadFile(file, POST_IMG_SUB_DIR);

            // 排除空文件、默认头像的无效返回
            if (!StringUtils.hasText(imgAccessUrl) || imgAccessUrl.equals(uploadFileUtil2.getDefaultAvatar())) {
                return Result.error("上传图片为空或格式不合法");
            }

            // 入库
            PostPicture picture = new PostPicture();
            picture.setImg(imgAccessUrl);
            picture.setCreateTime(LocalDateTime.now());
            int insert = postPictureDao.insert(picture);

            if (insert <= 0) {
                // 数据库失败，删除已上传文件
                String fileName = uploadFileUtil2.getFileNameFromUrl(imgAccessUrl);
                uploadFileUtil2.deleteFile(fileName, POST_IMG_SUB_DIR);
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
     * 批量图片上传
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
     * 关联图片到帖子
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> bindPictureToPost(Integer postId, List<Integer> pictureIds) {
        if (postId == null || postId <= 0) {
            return Result.error("帖子ID不合法");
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
            PostPicture pic = new PostPicture();
            pic.setPictureId(picId);
            pic.setPostId(postId);
            int update = postPictureDao.updateById(pic);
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
     * 按帖子ID查询图片URL
     */
    @Override
    public Result<List<String>> getImgUrlsByPostId(Integer postId) {
        List<String> imgUrls = new ArrayList<>();
        if (postId == null || postId <= 0) {
            return Result.success(imgUrls);
        }

        List<PostPicture> pictures = postPictureDao.selectByPostId(postId);
        if (pictures != null && !pictures.isEmpty()) {
            imgUrls = pictures.stream()
                    .map(PostPicture::getImg)
                    .filter(StringUtils::hasText)
                    .collect(Collectors.toList());
        }
        return Result.success(imgUrls);
    }

    @Override
    public Result<Integer> insertPicture(PostPicture picture) {
        if (picture == null || !StringUtils.hasText(picture.getImg())) {
            return Result.error("图片信息不能为空");
        }
        picture.setCreateTime(LocalDateTime.now());
        return postPictureDao.insert(picture) > 0
                ? Result.success(picture.getPictureId())
                : Result.error("插入图片记录失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Boolean> batchInsertPicture(List<PostPicture> pictureList) {
        if (pictureList == null || pictureList.isEmpty()) {
            return Result.success(false);
        }
        pictureList.forEach(pic -> {
            if (pic.getCreateTime() == null) {
                pic.setCreateTime(LocalDateTime.now());
            }
        });
        try {
            postPictureDao.batchInsert(pictureList);
            return Result.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量插入失败");
        }
    }
}