package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  9:31
 * @Version: 1.0
 */
@Data
public class RoleDTO {
    private String roleName;

    private Integer sort;

    private String status;

    @TableField(exist = false)
    private List<Integer> menuIds;

}
