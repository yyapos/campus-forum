package com.shenkong.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * 骑手身份证图片上传
 */
@Data
public class RiderImageDTO {
    private Integer riderId;          //骑手ID
    private String riderName;         //骑手姓名
    private String idCard;            //身份证号（18位）
    private MultipartFile frontImage; //身份证正面图片
    private MultipartFile backImage;  //身份证反面图片
}