package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_user
 */
@TableName(value ="t_user")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    /**
     * 用户Id
     */
    @TableId(value="userId",type = IdType.AUTO)
    private Integer userId;

    /**
     * 账号
     */
    private String account;

    /**
     * 密码
     */
    private String pwd;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 注册时间
     */
    private LocalDateTime registerTime;

    /**
     * 用户身份Id
     */
    private Integer identityId;

    /**
     * 申请提现金额
     */
    private BigDecimal applyMoney;

    /**
     * 所赚取总金额
     */
    private BigDecimal totalMoney;

    /**
     * 提现方式
     */
    private String applyWay;

    /**
     * 是否删除（0否1是）
     */
    private String delflag;
}