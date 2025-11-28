package com.shenkong.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_user
 */
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName(value ="t_user")
@Data
public class User {
    /**
     * 用户Id
     */
    @TableId(type = IdType.AUTO)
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
    private Date lastLoginTime;

    /**
     * 注册时间
     */
    private Date registeTime;

    /**
     * 用户身份Id
     */
    private Integer identityId;

    /**
     * 申请提现金额
     */
    private String applyMoney;

    /**
     * 所赚取总金额
     */
    private String totalMoney;

    /**
     * 提现方式
     */
    private String applyWay;

    /**
     * 是否删除（0否1是）
     */
    private String delflag;
}