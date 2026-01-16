package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

/**
 * 
 * @TableName t_notice
 */
@TableName(value ="t_notice")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notice {
    /**
     * 公告Id
     */
    @TableId(value="noticeId",type = IdType.AUTO)
    private Integer noticeId;

    /**
     * 公告标题
     */
    private String noticeName;

    /**
     * 图片
     */
    private String picture;

    @TableField(exist = false)
    private MultipartFile img;

    /**
     * 是否显示(0否1是)
     */
    private String isShow;

    /**
     * 添加日期
     */
    private LocalDateTime addTime;

    /**
     * 公告显示时间
     */
    private LocalDateTime showTime;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;
}