package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * 
 * @TableName t_outuser
 */
@TableName(value ="t_outuser")
@Data
public class Outuser {
    /**
     * 用户Id
     */
    @TableId(type = IdType.AUTO)
    private Integer outUserId;

    /**
     * 外部用户名称
     */
    private String outUserName;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 用户类型Id
     */
    private Integer outUserTypeId;

    /**
     * 所赚取总金额
     */
    private BigDecimal totalMoney;


    /**
     * 所在校区id
     */
    private Integer schoolId;




    /**
     * 性别
     */
    private String sex;
    private String openId;
    private String avatar;
    private LocalDateTime createTime;
    /**
     * 是否被拉黑（0否1是）
     */
    private String isBlack;
}