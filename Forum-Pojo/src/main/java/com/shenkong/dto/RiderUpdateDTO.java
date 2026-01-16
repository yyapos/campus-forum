package com.shenkong.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 骑手信息修改
 */
@Data
public class RiderUpdateDTO {
    private Integer riderId;       // 必传：骑手ID
    private String nickName;       // 可选：骑手昵称
    private String tel;            // 可选：手机号
    private String sex;            // 可选：性别
    private String address;        // 可选：住址
    private String emergencyContact; // 可选：紧急联系人
    private MultipartFile avatarFile;      // 可选：头像文件（前端上传的本地图片）
    private String riderAvatar;            //工具类生成的头像访问路径
}