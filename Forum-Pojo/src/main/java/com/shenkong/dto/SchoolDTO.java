package com.shenkong.dto;

import lombok.Data;

@Data
public class SchoolDTO {
    /**
     * 校区Id
     */
    private Integer schoolId;
    /**
     * 校园名称
     */
    private String schoolName;

    /**
     * 所在省份
     */
    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 区
     */
    private String area;

    /**
     * 详细地址
     */
    private String address;
    // 来自关联表 t_partner 的字段
    private String partnerNames;
}

