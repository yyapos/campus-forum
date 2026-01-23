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
import java.util.regex.Pattern;

/**
 * 文件上传工具类（服务器当前工作目录存储静态资源）
 * @Author 你的名字
 * @Date 2025/11/29 下午5:22
 * @Version 1.0
 */
@Component
public class FileUploadUtil {

    /**
     * 基础存储路径（默认使用当前工作目录，可通过配置文件覆盖）
     * 配置示例：file.upload.base-path=./upload （相对路径）或 /opt/upload（绝对路径）
     */
    @Value("${file.upload.base-path:${user.dir}}") // 默认为 System.getProperty("user.dir")
    private String basePath;

    /**
     * 静态资源子目录（如 images/campus，可通过配置文件指定）
     * 配置示例：file.upload.sub-dir=images/campus
     */
    @Value("${file.upload.sub-dir:test/upload}")
    private String subDir;

    /**
     * 访问路径前缀（如 http://xxx.com/static/）
     */
    @Value("${file.upload.access-path}")
    private String accessPath;

    /**
     * 默认头像路径（文件不存在时返回）
     */
    @Value("${file.upload.default-avatar}")
    private String defaultAvatar;

    /**
     * 最大文件大小限制（默认5MB，可通过配置文件覆盖）
     * 配置示例：file.upload.max-size=10485760 （10MB）
     */
    @Value("${file.upload.max-size:5242880}")
    private long maxFileSize;

    /**
     * 支持的文件后缀（头像专用）
     */
    private static final String SUPPORTED_SUFFIXES = ".jpg,.jpeg,.png,.gif";

    /**
     * 初始化：检查并创建存储目录
     */
    @PostConstruct
    public void initStorageDir() {
        // 拼接完整存储目录路径（兼容 Windows/Linux 路径分隔符）
        File storageDir = Paths.get(basePath, subDir).toFile();

        // 检查目录是否存在，不存在则创建（包括多级目录）
        if (!storageDir.exists()) {
            boolean created = storageDir.mkdirs();
            if (created) {
                System.out.printf("存储目录创建成功：%s%n", storageDir.getAbsolutePath());
            } else {
                throw new RuntimeException("存储目录创建失败！请检查目录权限：" + storageDir.getAbsolutePath());
            }
        }

        // 检查目录是否可写
        if (!storageDir.canWrite()) {
            throw new RuntimeException("存储目录无写入权限：" + storageDir.getAbsolutePath());
        }
    }

    /**
     * 上传头像文件（核心方法）
     * @param avatarFile 上传的文件（MultipartFile）
     * @return 文件访问路径
     * @throws IOException  IO异常
     * @throws IllegalArgumentException 参数非法异常
     */
    public String uploadAvatar(MultipartFile avatarFile) throws IOException {
        // 1. 校验文件是否为空
        if (avatarFile == null || avatarFile.isEmpty()) {
            System.out.println("上传文件为空，返回默认头像");
            return defaultAvatar;
        }

        // 2. 校验文件大小
        if (avatarFile.getSize() > maxFileSize) {
            throw new IllegalArgumentException(
                    String.format("文件大小超出限制！最大支持 %.2fMB", maxFileSize / 1024.0 / 1024.0)
            );
        }

        // 3. 校验文件后缀和文件名
        String originalFilename = avatarFile.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new IllegalArgumentException("上传文件无后缀名，不支持该格式");
        }

        // 提取后缀（转小写，避免大小写问题）
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if (!SUPPORTED_SUFFIXES.contains(suffix)) {
            throw new IllegalArgumentException("仅支持 " + SUPPORTED_SUFFIXES.replace(",", "、") + " 格式的头像");
        }

        // 4. 生成唯一文件名（避免文件名冲突）
        String fileName = UUID.randomUUID().toString() + suffix;

        // 5. 拼接最终存储文件路径
        File storageDir = Paths.get(basePath, subDir).toFile();
        File destFile = new File(storageDir, fileName); // 正确的路径拼接方式

        // 6. 保存文件到服务器
        try {
            avatarFile.transferTo(destFile);
            System.out.printf("文件上传成功：%s%n", destFile.getAbsolutePath());
        } catch (IOException e) {
            throw new IOException("文件保存失败：" + e.getMessage(), e);
        }

        // 7. 生成访问路径（拼接访问前缀 + 子目录 + 文件名）
        // 处理 accessPath 结尾是否有 "/"，避免路径错误（如 accessPath 是 http://xxx.com/static 则补 "/"）
        String finalAccessPath = accessPath.endsWith("/") ? accessPath : accessPath + "/";
        // 子目录替换为 URL 路径分隔符（/），兼容 Linux/Windows
        String urlSubDir = subDir.replace(File.separator, "/");
        return finalAccessPath + urlSubDir + "/" + fileName;
    }

    // ------------------- 辅助方法（可选）-------------------
    /**
     * 获取存储目录绝对路径（用于调试或外部调用）
     */
    public String getStorageDirAbsolutePath() {
        return Paths.get(basePath, subDir).toFile().getAbsolutePath();
    }

    /**
     * 删除指定文件名的文件（用于文件更新/删除功能）
     * @param fileName 文件名（不含路径，如 xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx.jpg）
     * @return 删除成功返回 true，失败返回 false
     */
    public boolean deleteFile(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return false;
        }
        File file = Paths.get(basePath, subDir, fileName).toFile();
        if (file.exists() && file.isFile()) {
            boolean deleted = file.delete();
            System.out.printf("文件删除%s：%s%n", deleted ? "成功" : "失败", file.getAbsolutePath());
            return deleted;
        }
        return false;
    }

//package com.shenkong.util;
//
//import ch.qos.logback.core.util.FileUtil;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.File;
//import java.io.IOException;
//import java.util.UUID;
//
///**
// * @Author 写你的名字
// * @Date 2025/11/29 下午5:22 （可以根据需要修改）
// * @Version 1.0 （版本号）
// */
//@Component
//public class FileUploadUtil {
////    @Value("${file.upload.base-path}")
////    private String basePath;
//    @Value("${file.upload.access-path}")
//    private String accessPath;
//    @Value("${file.upload.default-avatar}")
//    private String defaultAvatar;
//
//    public String uploadAvatar(MultipartFile avatarFile) throws IOException {
//        if(avatarFile ==null || avatarFile.isEmpty()){
//            return defaultAvatar;
//        }
//        //校验文件类型
//        String originalFilename= avatarFile.getOriginalFilename();
//        if(originalFilename ==null){
//            throw new IllegalArgumentException("上传文件无后缀名，不支持该格式");
//        }
//        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
//        if(!".jpg,.jpeg,.png,.gif".contains(suffix)){
//            throw new IllegalArgumentException("仅支持jpg、jpeg、png、gif格式的头像");
//        }
//        //生成唯一文件名
//        String property = System.getProperty("user.dir");
//        File file = new File(property + "/" + "/images/campus/");
//        String fileName = UUID.randomUUID().toString() + suffix;
//
////        File storageDir  = new File(basePath);
//        if(!file.exists()){
//            file.mkdirs();
//        }
//        //保存文件
//        File destFile  = new File(property + "/" + "/images/campus/"+file.getPath());
//        avatarFile.transferTo(destFile);
//        //生成访问路径
//        return accessPath+fileName;
//    }
//}
}