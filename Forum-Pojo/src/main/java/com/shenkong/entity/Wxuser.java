package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName t_wxuser
 */
@TableName(value ="t_wxuser")
@Data
public class Wxuser {
    /**
     * 微信用户id
     */
    @TableId
    private Integer wxId;

    /**
     * 微信登录唯一标识
     */
    private String openId;

    /**
     * 昵称
     */
    private String nickName;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 注册时间
     */
    private Date createTime;
    private String tel;
}