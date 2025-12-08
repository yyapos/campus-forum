package com.shenkong.dto;

import lombok.Data;

@Data
public class PartnerSimpleDTO {
    /**
     * 合伙人ID
     */
    private Integer partnerId;

    /**
     * 合伙人名称
     */
    private String partnerName;
}