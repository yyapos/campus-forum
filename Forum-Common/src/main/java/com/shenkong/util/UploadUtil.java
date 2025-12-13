package com.shenkong.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/5  9:37
 * @Version: 1.0
 */
@Component
public class UploadUtil {
    @Value("${file.upload.base-path}")
    private String basePath;
    @Value("${file.upload.access-path}")
    private String accessPath;
    @Value("${file.upload.default-avatar}")
    private String defaultAvatar;


    public String uploadAvatar(MultipartFile avatarFile) throws IOException {
        if(avatarFile ==null || avatarFile.isEmpty()){
            return defaultAvatar;
        }
        //校验文件类型
        String originalFilename= avatarFile.getOriginalFilename();
        if(originalFilename ==null){
            throw new IllegalArgumentException("上传文件无后缀名，不支持该格式");
        }
        String suffix = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
        if(!".jpg,.jpeg,.png,.gif".contains(suffix)){
            throw new IllegalArgumentException("仅支持jpg、jpeg、png、gif格式的头像");
        }
        //生成唯一文件名
        String fileName = UUID.randomUUID().toString() + suffix;

        File storageDir  = new File(basePath);
        if(!storageDir.exists()){
            storageDir.mkdirs();
        }
        //保存文件
        File destFile  = new File(basePath+fileName);
        avatarFile.transferTo(destFile);
        //生成访问路径
        return basePath+accessPath+fileName;
    }

    public String getDefaultAvatar() {
        return this.defaultAvatar;
    }


}

