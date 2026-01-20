package com.shenkong.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartnerCountSchoolDTO{
    private String schoolName;
    private BigDecimal totalPartnerProfit;
    private Integer todayOrderCount;
    private BigDecimal avgSevenDayProfit;
    private BigDecimal avgSevenDayOrderCount;
}