package com.shenkong.dto;

import lombok.Data;

/**
 * 骑手接单
 */
@Data
public class OrderReceiveDTO {
    //骑手ID
    private Integer riderId;
    //骑手经度
    private Double riderLng;
    //骑手纬度
    private Double riderLat;
    //要接的订单ID
    private Integer orderId;
}