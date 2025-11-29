package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PartnerDTO {
    /**
     * 合伙人Id
     */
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
     * 组合审核状态（中文：待审核/审核通过/审核失败）
     */
    private String auditStatus;

    private Integer userId;
}
