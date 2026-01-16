package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PartnerListVO {
    /**
     * 合伙人Id
     */
    private Integer partnerId;

    /**
     * 合伙人姓名
     */
    private String partnerName;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 校区名称
     */
    private String schoolName;

    /**
     * 申请时间（数据库t_partner.applyTime字段）
     */
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime applyTime;

    /**
     * 打款账户
     */
    private String paymentAccount;

    /**
     * 审核状态名称（如：待审核/审核通过/审核失败）
     */
    private String auditStatus;
    //合伙人头像
    private String partnerAvatar;
    //备注
    private String remark;
}