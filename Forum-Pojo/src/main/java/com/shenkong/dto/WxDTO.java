package com.shenkong.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author 写你的名字
 * @Date 2025/12/15 下午4:28 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class WxDTO {
    private Integer outUserId;
    private String outUserName;
    private String tel;
    private String sex;
    private String schoolName;
    private String outUserTypeName;
    private MultipartFile avatar;
}
