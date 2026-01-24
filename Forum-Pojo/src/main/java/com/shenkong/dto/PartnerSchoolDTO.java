package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 合伙人关联的校区DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerSchoolDTO {
    /**
     * 校区ID
     */
    private Integer schoolId;
    /**
     * 校区名称
     */
    private String schoolName;
}