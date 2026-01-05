package com.shenkong.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 骑手登录返回VO（匹配指定格式）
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
    private String token; // 登录令牌
}