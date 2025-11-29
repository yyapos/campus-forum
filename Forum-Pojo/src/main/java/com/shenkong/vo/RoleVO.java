package com.shenkong.vo;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  9:57
 * @Version: 1.0
 */
@Data
public class RoleVO {
    /**
     * 角色名称
     */
    private String roleName;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
