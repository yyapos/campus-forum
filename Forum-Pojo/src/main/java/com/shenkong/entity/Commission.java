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
 * @TableName t_commission
 */
@TableName(value ="t_commission")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Commission {
    /**
     * 分佣Id
     */
    @TableId(value="commissionId",type = IdType.AUTO)
    private Integer commissionId;

    /**
     * 分佣分类名字
     */
    private String commissionName;

    /**
     * 上一级Id
     */
    private Integer preId;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 是否删除
     */
    private String delflag;

    /**
     * 分佣比例
     */
    private BigDecimal commissionRate;
}