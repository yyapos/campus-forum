package com.shenkong.dto;

import lombok.Data;

/**
 * @Author 写你的名字
 * @Date 2025/12/2 下午7:23 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class MenuDTO {
    private Integer menuId;
    private String menuName;
    private String status;
    private Integer pageIndex;
    private Integer pageSize;
}
