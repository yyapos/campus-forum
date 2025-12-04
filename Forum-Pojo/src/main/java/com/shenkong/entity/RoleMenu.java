package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 
 * @TableName t_role_menu
 */
@TableName(value ="t_role_menu")
@Data
public class RoleMenu {
    /**
     * 角色Id
     */
    private Integer roleId;

    /**
     * 菜单Id
     */
    private Integer menuId;
}