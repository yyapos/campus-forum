package com.shenkong.pay;

import lombok.Data;

@Data
public class Amount {
    private Integer total;
    private String currency = "CNY";
}
