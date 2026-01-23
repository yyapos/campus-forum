package com.shenkong.exception;

import lombok.Data;

/**
 * @Author 写你的名字
 * @Date 2026/1/23 上午11:50 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class PartnerTokenException extends RuntimeException{
    private int code;
    public PartnerTokenException(String message) {
        super(message);
        this.code = 401; // 默认未授权状态码
    }

    public PartnerTokenException(int code, String message) {
        super(message);
        this.code = code;
    }
}
