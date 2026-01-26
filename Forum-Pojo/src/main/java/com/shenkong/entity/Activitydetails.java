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
 * @TableName t_activitydetails
 */
@TableName(value ="t_activitydetails")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Activitydetails {
    /**
     * 活动详情Id
     */
    @TableId(value="activityDetailsId",type = IdType.AUTO)
    private Integer activityDetailsId;

    /**
     * 活动Id
     */
    private Integer activityId;

    /**
     * 加入时间
     */
    private LocalDateTime joinTime;

    private String joinName;

    private String tel;

    @TableField(exist = false)
    private Integer playeramount;

    private Integer outUserId;

    private Integer status;

    private Integer delflag;
}