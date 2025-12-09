package com.shenkong.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;


/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/9  9:37
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayDTO {
    private String paymentAccount;


    private String payName;

    /**
     * 支付日期
     */
    private LocalDate payTime;

    private Integer pageNum;

    private Integer pageSize;

}
