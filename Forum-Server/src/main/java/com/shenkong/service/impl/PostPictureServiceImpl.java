package com.shenkong.service.impl;

import com.shenkong.dao.PostPictureDao;
import com.shenkong.entity.PostPicture;
import com.shenkong.service.PostPictureService;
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

/**
 * 帖子图片服务实现类（纯自定义，无ServiceImpl继承）
 */
@Service
public class PostPictureServiceImpl implements PostPictureService {

    // 图片存储路径（application.yml中配置）
    @Value("${file.upload.base-path}")
    private String uploadPath;

    @Autowired
    private PostPictureDao postPictureDao;

    /**
     * 上传单张图片
     */
    @Override
    public Result<Integer> uploadPicture(MultipartFile file) {
        // 1. 参数校验
        if (file == null || file.isEmpty()) {
            return Result.error("上传的图片不能为空");
        }

        // 2. 校验文件格式（仅允许jpg/png/jpeg）
        String originalFilename = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFilename) ||
                (!originalFilename.endsWith(".jpg") && !originalFilename.endsWith(".png") && !originalFilename.endsWith(".jpeg"))) {
            return Result.error("仅支持jpg/png/jpeg格式的图片");
        }

        // 3. 处理文件名（避免重复）
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + suffix;

        // 4. 创建存储目录
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            boolean mkdirs = dir.mkdirs();
            if (!mkdirs) {
                return Result.error("图片存储目录创建失败");
            }
        }

        // 5. 保存文件到本地
        File destFile = new File(uploadPath + newFileName);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("图片保存失败：" + e.getMessage());
        }

        // 6. 保存图片信息到数据库
        PostPicture picture = new PostPicture();
        picture.setImg(uploadPath + newFileName); // 存储图片路径
        picture.setCreateTime(LocalDateTime.now());
        int insert = postPictureDao.insert(picture);
        if (insert <= 0) {
            // 图片保存成功但数据库记录失败，删除本地文件
            if (destFile.exists()) {
                destFile.delete();
            }
            return Result.error("图片信息保存到数据库失败");
        }

        // 7. 返回图片ID
        return Result.success(picture.getPictureId());
    }

    /**
     * 批量上传图片
     */
    @Override
    public Result<List<Integer>> batchUploadPicture(List<MultipartFile> files) {
        List<Integer> pictureIds = new ArrayList<>();
        if (files == null || files.isEmpty()) {
            return Result.success(pictureIds);
        }

        for (MultipartFile file : files) {
            // 调用uploadPicture，获取每个文件的上传结果
            Result<Integer> uploadResult = uploadPicture(file);
            // 必须判断：上传成功 且 data（图片ID）不为null
            if (uploadResult.isSuccess() && uploadResult.getData() != null) {
                pictureIds.add(uploadResult.getData()); // 把图片ID加入列表
            } else {
                // 可选：打印失败日志
                System.out.println("图片上传失败：" + uploadResult.getMsg());
            }
        }

        // 返回收集到的图片ID列表（即使部分失败，也返回成功的ID）
        return Result.success(pictureIds);
    }

    /**
     * 关联图片到帖子
     */
    @Override
    public Result<Boolean> bindPictureToPost(Integer postId, List<Integer> pictureIds) {
        // 1. 参数校验
        if (postId == null || pictureIds == null || pictureIds.isEmpty()) {
            return Result.error("帖子ID和图片ID列表不能为空");
        }

        // 2. 批量更新图片的postId
        int successCount = 0;
        for (Integer pictureId : pictureIds) {
            PostPicture picture = new PostPicture();
            picture.setPictureId(pictureId);
            picture.setPostId(postId);
            int update = postPictureDao.updateById(picture);
            if (update > 0) {
                successCount++;
            }
        }

        // 3. 判断是否全部关联成功
        if (successCount == pictureIds.size()) {
            return Result.success(true);
        } else {
            return Result.error("部分图片关联失败，成功关联" + successCount + "张，总数" + pictureIds.size() + "张");
        }
    }

    /**
     * 根据帖子ID查询图片URL列表
     */
    @Override
    public Result<List<String>> getImgUrlsByPostId(Integer postId) {
        List<String> imgUrls = new ArrayList<>();
        if (postId == null) {
            return Result.success(imgUrls);
        }

        // 查询图片列表
        List<PostPicture> pictures = postPictureDao.selectByPostId(postId);
        if (pictures != null && !pictures.isEmpty()) {
            for (PostPicture picture : pictures) {
                if (StringUtils.hasText(picture.getImg())) {
                    imgUrls.add(picture.getImg());
                }
            }
        }
        return Result.success(imgUrls);
    }

    /**
     * 插入单张图片记录（内部调用）
     */
    @Override
    public Result<Integer> insertPicture(PostPicture picture) {
        if (picture == null || !StringUtils.hasText(picture.getImg())) {
            return Result.error("图片信息不能为空");
        }
        picture.setCreateTime(LocalDateTime.now());
        int insert = postPictureDao.insert(picture);
        if (insert > 0) {
            return Result.success(picture.getPictureId());
        } else {
            return Result.error("图片记录插入失败");
        }
    }

    /**
     * 批量插入图片记录（内部调用）
     */
    @Override
    public Result<Boolean> batchInsertPicture(List<PostPicture> pictureList) {
        if (pictureList == null || pictureList.isEmpty()) {
            return Result.success(false);
        }

        try {
            postPictureDao.batchInsert(pictureList);
            return Result.success(true);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("批量插入图片记录失败：" + e.getMessage());
        }
    }
}