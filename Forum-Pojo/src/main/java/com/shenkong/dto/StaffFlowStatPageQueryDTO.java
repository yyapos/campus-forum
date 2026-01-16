package com.shenkong.dto;

import lombok.Data;

@Data
public class StaffFlowStatPageQueryDTO {
    /** 页码，默认1（对应返回的current） */
    private Integer pageNum = 1;
    /** 页大小，默认10（对应返回的size） */
    private Integer pageSize = 10;
    /** 统计月份（格式：yyyy-MM，可选） */
    private String statMonth;
    /** 服务人员ID（可选，不传则查所有人） */
    private String serviceStaffId;
    /** 服务人员名称*/
    private String serviceStaffName;
}