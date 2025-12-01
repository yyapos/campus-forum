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
     * 合伙人Id
     */
    private Integer partnerId;

    /**
     * 是否删除
     */
    private String delflag;
    @TableField(exist = false)
    //用于接收关联查询的合伙人姓名（不存库，仅返回给前端）
    private String partnerName;
}