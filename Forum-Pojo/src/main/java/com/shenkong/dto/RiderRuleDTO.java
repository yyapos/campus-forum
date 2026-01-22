package com.shenkong.dto;

import java.math.BigDecimal;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RiderRuleDTO {
    /** 每公里运费单价 */
    private BigDecimal perKmFee;
    /** 日间附加费 */
    private BigDecimal dayFee;
    /** 夜间附加费 */
    private BigDecimal nightFee;
}
