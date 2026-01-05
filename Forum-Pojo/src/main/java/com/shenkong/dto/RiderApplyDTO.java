package com.shenkong.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 骑手提现申请
 */
@Data
public class RiderApplyDTO {
    private Integer riderId;       //骑手ID
    private BigDecimal applyMoney; //提现金额
    private Integer platformId;    //提现平台ID
    private BigDecimal withdrawal; // 申请时的骑手余额
    private String applyStatus;    // 提现审核状态
}