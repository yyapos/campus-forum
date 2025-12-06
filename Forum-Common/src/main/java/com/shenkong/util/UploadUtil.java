package com.shenkong.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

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




}

