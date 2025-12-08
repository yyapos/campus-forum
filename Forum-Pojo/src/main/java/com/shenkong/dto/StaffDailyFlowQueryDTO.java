package com.shenkong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class StaffDailyFlowQueryDTO {
    /** 页码，默认1 */
    private Integer pageNum = 1;
    /** 页大小，默认31（最多一个月31天） */
    private Integer pageSize = 31;
    /** 服务人员ID（必传） */
    @NotBlank(message = "服务人员ID不能为空")
    private String serviceStaffId;
    /** 统计月份（必传，格式：yyyy-MM） */
    @NotBlank(message = "统计月份不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "统计月份格式必须为yyyy-MM")
    private String statMonth;
}
