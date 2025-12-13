package com.shenkong.dto;

import lombok.Data;

@Data
public class OrderStatusDTO {
    private Integer dkey; // 状态编码
    private String dictionaryName; // 状态名称
}
