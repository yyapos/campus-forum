package com.shenkong.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;


/**
 * 品类某天流水查询入参DTO
 */
@Data
public class CategoryDaySingleFlowDTO {
    /** 品类ID（必填） */
    @NotNull(message = "品类ID不能为空")
    private Integer goodsTypeId;

    /** 统计日期（格式：yyyy-MM-dd，必填） */
    @NotBlank(message = "统计日期不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "日期格式错误，正确格式：yyyy-MM-dd")
    private String statDate;
}