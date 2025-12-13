package com.shenkong.dto;

import lombok.Data;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/10  10:04
 * @Version: 1.0
 */
@Data
public class RoleGetDTO {
    private String roleName;

    private String status;

    private Integer pageNum;

    private Integer pageSize;
}
