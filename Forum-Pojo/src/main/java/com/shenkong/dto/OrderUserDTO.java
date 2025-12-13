package com.shenkong.dto;

import lombok.Data;

@Data
public class OrderUserDTO {
    /**
     * 地址ID（新增字段）
     */
    private Integer outUserAddressId;
    /**
     * 联系人姓名
     */
    private String contactName;

    /**
     * 脱敏手机号
     */
    private String desensitizedTel;

    /**
     * 联系人地址
     */
    private String contactAddress;
}