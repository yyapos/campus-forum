package com.shenkong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 个人某天流水查询入参DTO
 */
@Data
public class StaffDaySingleFlowQueryDTO {
    /** 服务人员ID（必填） */
    @NotNull(message = "服务人员ID不能为空")
    private Long serviceStaffId;
    /** 详情对应的统计月份（格式：yyyy-MM，必填，用于限制日期所属月份） */
    @NotBlank(message = "统计月份不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "统计月份格式错误，正确格式：yyyy-MM")
    private String statMonth;

    /** 统计日期（格式：yyyy-MM-dd，必填） */
    @NotBlank(message = "统计日期不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "日期格式错误，正确格式：yyyy-MM-dd")
    private String statDate;
}
