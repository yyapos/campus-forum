package com.shenkong.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MerchantHeaderVO {
    private String merchantName;
    private BigDecimal minorderamount;
    private String logo;
    private BigDecimal fee;
    private String isopen;
}
