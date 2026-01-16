package com.shenkong.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActivityPicture {
    private Integer pictureId;      // 图片ID（自增）
    private Integer activityId;     // 关联活动ID
    private String img;             // 图片存储路径
    private LocalDateTime createTime; // 上传时间
}