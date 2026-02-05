package com.shenkong.util;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Component
public class UploadFileUtil2 {
    @Value("${file.upload.base-path:${user.dir}}")
    private String basePath;

    @Value("${file.upload.sub-dir:test/upload}")
    private String subDir;

    @Value("${file.upload.access-path}")
    private String accessPath;

    @Value("${file.upload.default-avatar}")
    private String defaultAvatar;

    @Value("${file.upload.max-size:5242880}")
    private long maxFileSize;

    private static final String SUPPORTED_SUFFIXES = ".jpg,.jpeg,.png,.gif";

    @PostConstruct
    public void initStorageDir() {
        // 初始化头像、帖子、活动图片目录（和帖子逻辑一致）
        initDir(subDir + "/avatar");      // 头像：项目根目录/images/campus/avatar
        initDir(subDir + "/postImg");     // 帖子：项目根目录/images/campus/postImg
        initDir(subDir + "/activityImg"); // 活动：项目根目录/images/campus/activityImg
        initDir(subDir + "/modelImg");
    }

    /**
     * 通用目录初始化（适配sub-dir配置）
     */
    private void initDir(String dir) {
        // 完整存储路径：basePath（项目根目录） + dir（images/campus/xxx）
        File storageDir = Paths.get(basePath, dir).toFile();
        if (!storageDir.exists()) {
            boolean created = storageDir.mkdirs();
            if (created) {
                System.out.printf("存储目录创建成功：%s%n", storageDir.getAbsolutePath());
            } else {
                throw new RuntimeException("存储目录创建失败！请检查目录权限：" + storageDir.getAbsolutePath());
            }
        }
        if (!storageDir.canWrite()) {
            throw new RuntimeException("存储目录无写入权限：" + storageDir.getAbsolutePath());
        }
    }

    public String uploadAvatar(MultipartFile avatarFile) throws IOException {
        // 头像存储到：images/campus/avatar
        return uploadFile(avatarFile, subDir + "/avatar");
    }

    /**
     * 通用文件上传（适配你的相对路径配置）
     * @param file 上传文件
     * @param customSubDir 存储子目录（如：images/campus/activityImg）
     * @return 访问相对路径（如：/images/partners/activityImg/xxx.png）
     */
    public String uploadFile(MultipartFile file, String customSubDir) throws IOException {
        // 1. 空文件返回默认头像
        if (file == null || file.isEmpty()) {
            System.out.println("上传文件为空，返回默认头像");
            return defaultAvatar;
        }

        // 2. 大小校验
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException(
                    String.format("文件大小超出限制！最大支持 %.2fMB", maxFileSize / 1024.0 / 1024.0)
            );
        }

        // 3. 格式校验
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("上传文件无后缀名，不支持该格式");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!SUPPORTED_SUFFIXES.contains(suffix)) {
            throw new IllegalArgumentException("仅支持 " + SUPPORTED_SUFFIXES.replace(",", "、") + " 格式的文件");
        }

        // 4. 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + suffix;

        // 5. 拼接存储路径：项目根目录 + customSubDir + 文件名
        File storageDir = Paths.get(basePath, customSubDir).toFile();
        File destFile = new File(storageDir, fileName);

        // 6. 保存文件
        try {
            file.transferTo(destFile);
            System.out.printf("文件上传成功：%s%n", destFile.getAbsolutePath());
        } catch (IOException e) {
            throw new IOException("文件保存失败：" + e.getMessage(), e);
        }

        // 7. 生成访问相对路径（关键！和帖子逻辑一致）
        // 存储目录：images/campus/activityImg → 访问前缀：/images/partners/activityImg
        String relativeDir = customSubDir.replace(subDir + "/", ""); // 得到：activityImg
        String finalAccessPath = accessPath.endsWith("/") ? accessPath : accessPath + "/";
        return finalAccessPath + relativeDir + "/" + fileName;
    }

    // 辅助方法保持不变
    public String getStorageDirAbsolutePath() {
        return Paths.get(basePath, subDir).toFile().getAbsolutePath();
    }

    public boolean deleteFile(String fileName) {
        return deleteFile(fileName, subDir + "/avatar");
    }

    public boolean deleteFile(String fileName, String customSubDir) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        File file = Paths.get(basePath, customSubDir, fileName).toFile();
        if (file.exists() && file.isFile()) {
            boolean deleted = file.delete();
            System.out.printf("文件删除%s：%s%n", deleted ? "成功" : "失败", file.getAbsolutePath());
            return deleted;
        }
        return false;
    }

    public String getDefaultAvatar() {
        return this.defaultAvatar;
    }

    public String getFileNameFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        return url.substring(url.lastIndexOf("/") + 1);
    }
}