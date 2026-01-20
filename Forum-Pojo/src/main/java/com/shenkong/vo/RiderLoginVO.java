package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 骑手登录
 */
@Data
public class RiderLoginVO {
    private Integer riderId;
    private String riderName;
    private String tel;
    private String sex;
    private String address;
    private String emergencyContact;
    private String nickName;
    private String riderAvatar;
    private String status;
    private String delflag;
    private BigDecimal withdrawal;
    private String statusName; // 审核状态名称
    private String token;
    private Integer orderCount;       // 骑手订单总数
    private BigDecimal mileage;       // 骑手总里程
}