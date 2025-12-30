package com.shenkong.entity;

import lombok.Data;

@Data
public class RiderImage {
    private Integer imageId;     // 图片ID
    private Integer riderId;     // 骑手ID
    private Integer imageType;   // 图片类型（1=身份证正面，2=身份证反面）
    private String imageUrl;     // 图片路径
    private String delflag;      // 是否删除
}