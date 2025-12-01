package com.shenkong.dto;

import lombok.Data;

import java.util.List;

@Data
public class ServicesDTO {
    // 服务类Id
    private Integer serviceId;
    // 服务名称
    private String serviceName;
    // 排序
    private Integer sort;
    // 状态
    private String status;
    // 是否允许线下交易
    private String isOfflineTransaction;
    // 上一级
    private Integer preId;

    // 子分类列表
    private List<ServicesDTO> children;
}
