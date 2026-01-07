package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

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
     * 上一级Id
     */
    private Integer preId;

    /**
     * 上级合伙人姓名（isPre=1时返回，0返回"无"）
     */
    private String parentPartnerName;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 邮箱
     */
    private String email;
    //二维码完整访问路径
    private String qrCodeUrl;
    /**
     * 推广码图片虚拟路径（例：/images/partners/xxx.jpg）
     */
    private String referralCode;

    /**
     * 打款账户
     */
    private String paymentAccount;

    /**
     * 审核状态（关联字典表名称）
     */
    private String auditStatus;
    // 审核状态（新增时必传）
    private String status;
    // 是否有上级合伙人（1=有，0=无）
    private String isPre;
    //接收前端传入的多个校区ID
    @TableField(exist = false)
    private List<Integer> schoolIds;
    //返回给前端的校区名称
    private String schoolNames;
    //临时接收SQL返回的校区ID字符串（如 "1,2,3"）
    private String schoolIdsStr;
    //备注
    private String remark;
    //合伙人头像
    private String partnerAvatar;
}