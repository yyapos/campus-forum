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
 * @TableName t_dictionary_type
 */
@TableName(value ="t_dictionary_type")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DictionaryType {
    /**
     * 字典类型Id
     */
    private Integer dictionaryTypeId;

    /**
     * 字典类型名称
     */
    private String dictionaryTypeName;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 备注
     */
    private String remarks;


    /**
     * 装态
     */
    private String status;

    /**
     * 是否删除
     */
    private String delflag;

    @TableField(exist = false)
    private Dictionary[] children;
}