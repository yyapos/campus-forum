package com.shenkong.dto;

import lombok.Data;

@Data
public class RiderCompletedOrderQueryDTO {
    //骑手ID
    private Integer riderId;
    private Integer pageNum;
    private Integer pageSize;
}