package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName t_menu
 */
@TableName(value ="t_menu")
@Data
public class Menu {
    /**
     * 菜单Id
     */
    @TableId(type = IdType.AUTO)
    private Integer menuId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 图标
     */
    private String icon;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 存储菜单级权限标识符：menu:user:manage
     */
    private String permissions;

    /**
     * 组件路径
     */
    private String componentPath;

    /**
     * 访问路径
     */
    private String accessPath;

    /**
     * 菜单状态
     */
    private String status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 是否外链
     */
    private String isOutLine;

    /**
     * 路由地址
     */
    private String routingAddress;

    /**
     * 上级菜单Id
     */
    private Integer preId;

    /**
     * 菜单类型
     */
    private String menuType;

    /**
     * 是否删除
     */
    private String delflag;

    /**
     * 是否显示
     */
    private String isShow;
}