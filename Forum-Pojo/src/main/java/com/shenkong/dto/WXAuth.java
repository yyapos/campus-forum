package com.shenkong.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 微信登录请求参数实体
 */
@Data
public class WXAuth {
    /**
     * 微信小程序登录凭证 code（前端通过 wx.login() 获取）
     */
    @NotBlank(message = "code 不能为空")
    private String code;

    /**
     * 微信用户昵称（可选，前端通过 wx.getUserProfile() 获取）
     */
    private String nickName;

    /**
     * 微信用户头像 URL（可选）
     */
    private String avatar;
    private String encryptedData;
    /**
     * 解密向量（新增！手机号解密必须）
     */
    private String iv;
}