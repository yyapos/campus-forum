package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StaffUpdateDTO {
    private Integer staffauditId;

    private String status;

    private String delflag;
}
