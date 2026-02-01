package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@TableName(value ="t_activity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    // 原有字段（保持不变）
    @TableId(value="activityId",type = IdType.AUTO)
    private Integer activityId;
    private String activityTitle;
    private LocalDateTime activityTime;
    private String isShow;
    private LocalDateTime createTime;
    private Integer activityPeopleNum;
    private String status;
    private String activityContent;
    private LocalDateTime applyStartTime;
    private LocalDateTime applyEndTime;
    private Integer schoolId;
    private String delflag;
    /**
     * 点赞数
     */
    private Integer likeNum;

    /**
     * 转发数
     */
    private Integer forwardNum;

    @TableField(exist = false)
    private String userName;

    /**
     * 收藏数
     */
    private Integer collectNum;

    // 新增：发布活动时接收图片ID列表（非数据库字段）
    @TableField(exist = false)
    private List<Integer> pictureIds;
    // 新增：查询活动时返回图片URL列表（非数据库字段）
    @TableField(exist = false)
    private List<String> imgUrls;

    @TableField(exist = false)
    private Integer playeramount;

    @TableField(exist = false)
    private Integer isLike;

    private Integer outUserId;

    @TableField(exist = false)
    private Integer isJoin;

    private String activityPosition;

    @TableField(exist = false)
    private List<ActivityComment> comments;

}