package com.shenkong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
/**
 * 服务人员年度汇总流水查询DTO
 */
@Data
public class StaffAnnualFlowQueryDTO {
    /** 页码，默认1 */
    private Integer pageNum = 1;
    /** 页大小，默认12（适配12个月） */
    private Integer pageSize = 12;
    /** 服务人员ID（必传） */
    @NotBlank(message = "服务人员ID不能为空")
    private String serviceStaffId;
    /** 统计年份（必传，格式：yyyy） */
    @NotBlank(message = "统计年份不能为空")
    @Pattern(regexp = "^\\d{4}$", message = "统计年份格式必须为yyyy")
    private String statYear;
}