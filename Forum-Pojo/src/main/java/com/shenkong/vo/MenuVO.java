package com.shenkong.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class MenuVO  {
    /**
     * 菜单Id
     */
    private Integer menuId;

    /**
     * 菜单名称
     */
    private String menuName;

    /**
     * 图标
     */
    private String icon;
    private String menuType;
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
    private String routingAddress;
    /**
     * 菜单状态
     */
    private String status;
    private Integer preId;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    private List<MenuVO> children;

}