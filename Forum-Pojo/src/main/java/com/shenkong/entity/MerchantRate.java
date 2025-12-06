package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName(value ="t_merchantrate")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantRate {
    /**
     * 商家佣金比例Id
     */
    @TableId(value="merchantRateId",type = IdType.AUTO)
    private Integer merchantRateId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 佣金比例
     */
    private BigDecimal commissionRate;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 删除标识（0否1是）
     */
    @TableLogic
    private String delFlag;
}
