package com.shenkong.dto;

import lombok.Data;

import java.util.List;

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
    //接收SQL返回的逗号分隔ID字符串（仅后端用）
    private String partnerIdsStr;
    //合伙人ID（逗号分隔字符串）
    private List<Integer> partnerIds;
}

