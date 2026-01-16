package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/3  10:28
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "t_payhistory")
public class PayHistory {
    @TableId(type = IdType.AUTO)
    private Integer payhistoryId;

    private Integer payId;

    private String toPayType;

    private String payMoney;

    private LocalDateTime payTime;

    private String receivingAccount;

    private String payName;

    private String tel;

    @TableField(exist = false)
    private String paymentAccount;

}
