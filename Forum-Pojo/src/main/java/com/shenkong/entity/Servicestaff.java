package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_servicestaff
 */
@TableName(value ="t_servicestaff")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Servicestaff {
    /**
     * 服务人员id
     */
    @TableId(value="serviceStaffId",type = IdType.AUTO)
    private Integer serviceStaffId;

    /**
     * 服务人员姓名
     */
    private String serviceStaffName;

    /**
     * 服务id
     */
    private Integer serviceId;

    /**
     * 订单id
     */
    private Integer orderId;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;
}