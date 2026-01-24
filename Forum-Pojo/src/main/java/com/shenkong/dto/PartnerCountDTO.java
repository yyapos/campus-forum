package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCountDTO{
    private Integer schoolId;
    private String schoolName;
    private Integer orderCount;
    private Integer rank;
}