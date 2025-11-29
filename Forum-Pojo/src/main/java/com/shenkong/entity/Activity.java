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

/**
 * 
 * @TableName t_activity
 */
@TableName(value ="t_activity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    /**
     * 活动Id
     */
    @TableId(value="activityId",type = IdType.AUTO)
    private Integer activityId;

    /**
     * 活动标题
     */
    private String activityTitle;

    /**
     * 活动时间
     */
    private LocalDateTime activityTime;

    /**
     * 是否显示
     */
    private String isShow;

    /**
     * 创建日期
     */
    private LocalDateTime createTime;

    /**
     * 活动限定人数
     */
    private Integer activityPeopleNum;

    /**
     * 审核状态
     */
    private String status;

    /**
     * 活动内容
     */
    private String activityContent;

    /**
     * 报名起始时间
     */
    private LocalDateTime applyStartTime;

    /**
     * 报名截止时间
     */
    private LocalDateTime applyEndTime;

    /**
     * 校区Id
     */
    private Integer schoolId;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;
    /**
     * 是否通过(0否1是)
     */
    private String isAccess;
}