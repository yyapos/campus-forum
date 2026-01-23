package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author 写你的名字
 * @Date 2026/1/19 下午4:36 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "t_partner")
public class PInfoDTO {
    private Integer partnerId;
    private String partnerName;
    private String tel;
    private String PreName;
    private String paymentAccount;
    private String partnerAvatar;
    private String referralCode;
}
