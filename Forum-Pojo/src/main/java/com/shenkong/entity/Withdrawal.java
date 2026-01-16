package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Date;
import lombok.Data;

/**
 * 
 * @TableName t_withdrawal
 */
@TableName(value ="t_withdrawal")
@Data
public class Withdrawal {
    /**
     * 用户和提现记录Id
     */
    @TableId
    private Integer opId;

    /**
     * 用户id
     */
    private Integer outuserId;

    /**
     * 申请体现金额
     */
    private BigDecimal applyMoney;

    /**
     * 体现平台
     */
    private String platform;

    /**
     * 审核状态1待审核2审核通过3审核失败
     */
    private String status;

    /**
     * 
     */
    private LocalDate withdrawalDate;
}