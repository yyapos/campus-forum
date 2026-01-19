package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合伙人校区统计查询参数DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCountQueryDTO {

    /**
     * 合伙人ID
     */
    private Integer partnerId;

    /**
     * 当前页码，默认为1
     */
    private Integer pageNum = 1;

    /**
     * 每页大小，默认为10
     */
    private Integer pageSize = 10;
}