package com.shenkong.dto;

import lombok.Data;

@Data
public class RiderOrderQueryDTO {
    //骑手ID
    private Integer riderId;
    //骑手经度
    private Double riderLng;
    //骑手纬度
    private Double riderLat;
    //页码，默认1
    private Integer pageNum = 1;
    //每页条数，默认10
    private Integer pageSize = 10;
}