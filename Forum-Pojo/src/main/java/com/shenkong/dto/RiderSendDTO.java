package com.shenkong.dto;

import lombok.Data;

@Data
public class RiderSendDTO {
    private Integer riderId; // 骑手ID
    private Double riderLng; // 骑手经度
    private Double riderLat; // 骑手纬度
    private Integer pageNum = 1; // 页码，默认1
    private Integer pageSize = 10; // 每页条数，默认10
}