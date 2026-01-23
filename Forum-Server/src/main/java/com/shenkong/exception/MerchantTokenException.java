package com.shenkong.exception;

import lombok.Data;

/**
 * 商家 Token 相关自定义异常
 */
@Data
public class MerchantTokenException extends RuntimeException {
    // 异常状态码
    private int code;

    public MerchantTokenException(String message) {
        super(message);
        this.code = 401; // 默认未授权状态码
    }

    public MerchantTokenException(int code, String message) {
        super(message);
        this.code = code;
    }
}