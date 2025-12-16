package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "t_outuser_address")
@Data
public class OrderUserAddress {
    /**
     * 用户地址表Id
     */
    @TableId(value="outUserAddressId",type = IdType.AUTO)
    private Integer outUserAddressId;

    /**
     * 用户Id
     */
    private Integer outUserId;

    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 联系人手机号
     */
    private String contactTel;

    /**
     * 地址
     */
    private String contactAddress;

    /**
     * 门牌号（新增字段）
     */
    private String doorNumber;

    /** 逻辑删除标识（0-未删除 1-已删除） */
    private String delflag;

    /**
     * 是否是默认地址（每个用户只能有一个）
     */
    private String defaultFlag;
}