package com.shenkong.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class AvatarUploadDTO {
    private Integer outUserId;       // 关联的用户ID（必传）
    private MultipartFile avatar;    // 头像文件（必传）
}