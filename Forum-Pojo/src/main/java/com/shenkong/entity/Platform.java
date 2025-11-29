package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_platform
 */
@TableName(value ="t_platform")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Platform {
    /**
     * 平台Id
     */
    @TableId(value="platformId",type = IdType.AUTO)
    private Integer platformId;

    /**
     * 平台名称
     */
    private String platformName;
}