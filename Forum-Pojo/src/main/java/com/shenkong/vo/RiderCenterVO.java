package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 骑手个人中心VO
 */
@Data
public class RiderCenterVO {
    // 骑手ID
    private Integer riderId;
    // 骑手头像
    private String riderAvatar;
    // 昵称
    private String nickName;
    // 余额
    private BigDecimal withdrawal;
    // 接单数
    private Integer orderCount;
    // 总里程（公里）
    private BigDecimal mileage;
}