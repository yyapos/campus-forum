package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Author 写你的名字
 * @Date 2025/12/1 上午10:27 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
@TableName("t_user_role")
public class UserRole {
    @TableId(value = "urId",type = IdType.AUTO)
    private Integer urId;
    @TableField("userId")
    private Integer userId;

    @TableField("roleId")
    private Integer roleId;
}
