package com.shenkong.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 服务人员多年流水查询DTO
 */
@Data
public class StaffMultiYearFlowQueryDTO {
    /** 页码，默认1 */
    private Integer pageNum = 1;
    /** 页大小，默认10（可覆盖） */
    private Integer pageSize = 10;
    /** 服务人员ID（必传） */
    @NotBlank(message = "服务人员ID不能为空")
    private String serviceStaffId;
    /** 起始年份（必传，格式：yyyy） */
    @NotBlank(message = "起始年份不能为空")
    @Pattern(regexp = "^\\d{4}$", message = "起始年份格式必须为yyyy")
    private String startYear;
    /** 结束年份（必传，格式：yyyy） */
    @NotBlank(message = "结束年份不能为空")
    @Pattern(regexp = "^\\d{4}$", message = "结束年份格式必须为yyyy")
    private String endYear;
    /** 校验：起始年份 ≤ 结束年份 */
    @AssertTrue(message = "起始年份不能大于结束年份")
    public boolean isYearValid() {
        if (startYear == null || endYear == null) {
            return true; // 空值由@NotBlank校验，此处仅校验数值
        }
        return Integer.parseInt(startYear) <= Integer.parseInt(endYear);
    }
}