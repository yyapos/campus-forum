package com.shenkong.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommissionDTO {
    // 分佣Id
    private Integer commissionId;
    // 分佣分类名字
    private String commissionName;
    // 上一级Id
    private Integer preId;
    // 创建时间
    private LocalDateTime createTime;
    // 分佣比例
    private BigDecimal commissionRate;
    // 子分类分佣列表
    private List<CommissionDTO> children;

}
