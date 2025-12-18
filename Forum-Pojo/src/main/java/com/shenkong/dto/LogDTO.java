package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author 写你的名字
 * @Date 2025/12/16 下午4:27 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class LogDTO {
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
        private String contentType;
        private Integer contentId;
        private Integer pageIndex;
        private Integer pageSize;

}
