package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * @TableName t_pay
 */
@TableName(value = "t_pay")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pay {
    /**
     * 支付Id
     */
    @TableId(value = "payId", type = IdType.AUTO)
    private Integer payId;

    /**
     * 打款账户
     */
    private String paymentAccount;

    private String openName;

    /**
     * 支付日期
     */
    private LocalDateTime payTime;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;

    private String tel;

    private String payName;


}