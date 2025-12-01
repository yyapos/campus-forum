package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_dictionary
 */
@TableName(value ="t_dictionary")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Dictionary {
    /**
     * 字典Id
     */
    @TableId(value="dictionaryId",type = IdType.AUTO)
    private Integer dictionaryId;

    /**
     * 字典名称
     */
    private String dictionaryName;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 状态
     */
    private String status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 是否删除
     */
    private String delflag;

    /**
     * 上一级
     */
    private Integer dictionaryTypeId;

    /**
     * 
     */
    private Integer dkey;
}