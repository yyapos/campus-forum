package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 
 * @TableName t_school
 */
@TableName(value ="t_school")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class School {
    /**
     * 校区Id
     */
    @TableId(value="schoolId",type = IdType.AUTO)
    private Integer schoolId;

    /**
     * 校园名称
     */
    private String schoolName;

    /**
     * 所在省份
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 区
     */
    private String area;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 是否删除
     */
    private String delflag;
    // 接收前端传入的多个合伙人ID
    @TableField(exist = false)
    private List<Integer> partnerIds;
    // 返回给前端的合伙人名称
    @TableField(exist = false)
    private String partnerNames;
}