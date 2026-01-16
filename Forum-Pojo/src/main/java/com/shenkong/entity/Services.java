package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_service
 */
@TableName(value ="t_services")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Services {
    /**
     * 服务类Id
     */
    @TableId(value="serviceId",type = IdType.AUTO)
    private Integer serviceId;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     */
    private String status;

    /**
     * 是否允许线下交易
     */
    private String isOfflineTransaction;

    /**
     * 上一级
     */
    private Integer preId;

    /**
     * 是否删除(0否1是)
     */
    @TableLogic
    private String delflag;
}