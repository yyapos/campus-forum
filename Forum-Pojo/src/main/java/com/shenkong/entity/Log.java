package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName t_log
 */
@TableName(value ="t_log")
@Data
public class Log {
    /**
     * 记录id
     */
    @TableId(type = IdType.AUTO)
    private Integer logId;

    /**
     * 用户id(未登录是0）
     */
    private Integer outUserId;

    /**
     * 页面url
     */
    private String pageUrl;

    /**
     * 访问时间
     */
    private LocalDateTime accessTime;
    private String contentType;
    private Integer contentId;
}