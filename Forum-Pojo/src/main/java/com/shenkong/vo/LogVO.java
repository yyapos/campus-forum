package com.shenkong.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author 写你的名字
 * @Date 2025/12/17 上午10:16 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class LogVO {
        /**
         * 记录id
         */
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
        private String postTitle;
        private String postContent;

    }

