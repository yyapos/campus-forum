package com.shenkong.util;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * 帖子/活动图片上传工具类（完全对齐 FileUploadUtil 逻辑）
 */
@Component
public class UploadFileUtil2 {

    // 完全复用 FileUploadUtil 的配置读取逻辑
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

    // 支持的文件后缀（帖子/活动图片和头像一致）
    private static final String SUPPORTED_SUFFIXES = ".jpg,.jpeg,.png,.gif";

    /**
     * 初始化：和 FileUploadUtil 完全一致，创建 basePath + subDir 目录
     */
    @PostConstruct
    public void initStorageDir() {
        File storageDir = Paths.get(basePath, subDir).toFile();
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

    /**
     * 上传帖子/活动图片（核心：完全对齐 FileUploadUtil 的路径逻辑）
     * @param file 上传的文件
     * @param typeDir 子类型目录（postImg/activityImg，拼在 subDir 下）
     * @return 文件访问路径
     * @throws IOException IO异常
     */
    public String uploadFile(MultipartFile file, String typeDir) throws IOException {
        // 1. 校验文件是否为空
        if (file == null || file.isEmpty()) {
            System.out.println("上传文件为空，返回默认头像");
            return defaultAvatar;
        }

        // 2. 校验文件大小
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException(
                    String.format("文件大小超出限制！最大支持 %.2fMB", maxFileSize / 1024.0 / 1024.0)
            );
        }

        // 3. 校验文件后缀
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("上传文件无后缀名，不支持该格式");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!SUPPORTED_SUFFIXES.contains(suffix)) {
            throw new IllegalArgumentException("仅支持 " + SUPPORTED_SUFFIXES.replace(",", "、") + " 格式的图片");
        }

        // 4. 生成唯一文件名
        String fileName = UUID.randomUUID().toString() + suffix;

        // 5. 拼接路径：basePath + subDir + typeDir（和 FileUploadUtil 一致，保留 subDir 层级）
        File storageDir = Paths.get(basePath, subDir, typeDir).toFile();
        // 确保子类型目录存在（postImg/activityImg）
        if (!storageDir.exists()) {
            storageDir.mkdirs();
        }
        File destFile = new File(storageDir, fileName);

        // 6. 保存文件（和 FileUploadUtil 一致）
        try {
            file.transferTo(destFile);
            System.out.printf("文件上传成功：%s%n", destFile.getAbsolutePath());
        } catch (IOException e) {
            throw new IOException("文件保存失败：" + e.getMessage(), e);
        }

        // 7. 生成访问URL：完全对齐 FileUploadUtil 的逻辑
        String finalAccessPath = accessPath.endsWith("/") ? accessPath : accessPath + "/";
        String urlSubDir = subDir.replace(File.separator, "/");
        // 拼接 typeDir（postImg/activityImg）
        return finalAccessPath + typeDir + "/" + fileName;
    }

    // 辅助方法：和 FileUploadUtil 对齐
    public String getStorageDirAbsolutePath() {
        return Paths.get(basePath, subDir).toFile().getAbsolutePath();
    }

    public boolean deleteFile(String fileName, String typeDir) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        File file = Paths.get(basePath, subDir, typeDir, fileName).toFile();
        if (file.exists() && file.isFile()) {
            boolean deleted = file.delete();
            System.out.printf("文件删除%s：%s%n", deleted ? "成功" : "失败", file.getAbsolutePath());
            return deleted;
        }
        return false;
    }

    public String getDefaultAvatar() {
        return defaultAvatar;
    }

    public String getFileNameFromUrl(String url) {
        if (url == null || url.isEmpty()) {
            return null;
        }
        return url.substring(url.lastIndexOf("/") + 1);
    }
}