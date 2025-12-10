package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/10  9:52
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("t_role_menu")
public class RoleMenu {

    private Integer roleId;

    private Integer menuId;
}
