package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/9  11:01
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PayHistoryDTO {

    private Integer payId;
    private LocalDate payTime;
    private String receivingAccount;

    private String payName;

    private Integer pageNum;

    private Integer pageSize;

}
