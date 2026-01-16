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
 * @TableName t_identity
 */
@TableName(value ="t_identity")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Identity {
    /**
     * 用户身份Id
     */
    @TableId(value="identityId",type = IdType.AUTO)
    private Integer identityId;

    /**
     * 用户身份名称
     */
    private String identityName;
}