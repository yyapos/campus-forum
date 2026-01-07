package com.shenkong.dto;

import lombok.Data;

@Data
public class RiderNearbyOrderDTO{
    // 骑手经纬度
    private Double riderLng; // 经度
    private Double riderLat; // 纬度
    // 分页参数
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}