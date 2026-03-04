package com.shenkong.vo;

import lombok.Data;

/**
 * 骑手信息
 */
@Data
public class RiderInfoVO {
    private String nickName;      // 骑手昵称
    private String tel;           // 手机号
    private String sex;           // 性别
    private String address;       // 住址
    private String emergencyContact; // 紧急联系人
    private String riderAvatar;   // 骑手头像路径
    private String status;
}