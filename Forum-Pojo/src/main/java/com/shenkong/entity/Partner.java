package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 
 * @TableName t_partner
 */
@TableName(value ="t_partner")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Partner {
    /**
     * 合伙人Id
     */
    @TableId(value="partnerId",type = IdType.AUTO)
    private Integer partnerId;

    /**
     * 合伙人姓名
     */
    private String partnerName;

    /**
     * 管理区域
     */
    private String address;

    /**
     * 上一级Id
     */
    private Integer preId;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 推广码
     */
    private String referralCode;

    /**
     * 是否删除
     */
    private String delflag;

    /**
     * 打款账户
     */
    private String paymentAccount;

    /**
     * 审核状态
     */
    private String status;
    /**
     * 是否通过(0否1是)
     */
    private String isAccess;
    /**
     * 分佣比例
     */
    private BigDecimal commissionRate;
    /**
     * 是否有上一级
     */
    private String isPre;
}