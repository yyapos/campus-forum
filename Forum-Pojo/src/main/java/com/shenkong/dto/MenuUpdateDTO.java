package com.shenkong.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author 写你的名字
 * @Date 2025/12/2 下午8:28 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class MenuUpdateDTO {
    private Integer MenuId;
    private String  MenuName;
    private String MenuType;
    private Integer preId;
    /**
     * 排序
     */
    private String permissions;
    private Integer sort;
    private MultipartFile icon;
    private String isShow;
    private String status;
    /**
     * 路由地址
     */
    private String routingAddress;
    /**
     * 组件路径
     */
    private String componentPath;

}
