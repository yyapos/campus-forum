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
 * @TableName t_merchant
 */
@TableName(value ="t_merchant")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Merchant {
    /**
     * 商家Id
     */
    @TableId(value="merchantId",type = IdType.AUTO)
    private Integer merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 所在区域
     */
    private String area;

    /**
     * 所属合伙人
     */
    private Integer partnerId;

    /**
     * 打款账户
     */
    private String paymentAccount;

    /**
     * 审核状态
     */
    private String status;

    /**
     * 地址
     */
    private String address;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;
    /**
     * 是否通过(0否1是)
     */
    private String isAccess;
}