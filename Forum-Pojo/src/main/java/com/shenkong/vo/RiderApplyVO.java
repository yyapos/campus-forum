package com.shenkong.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RiderApplyVO {
    // 骑手提现ID
    private Integer riderApplyId;
    // 骑手姓名
    private String riderName;
    // 提现申请时的余额
    private BigDecimal withdrawal;
    // 提现金额
    private BigDecimal applyMoney;
    // 骑手住址
    private String address;
    // 平台名称（来自t_platform）
    private String platformName;
    // 提现审核状态名称（来自字典表）
    private String auditStatus;
}
