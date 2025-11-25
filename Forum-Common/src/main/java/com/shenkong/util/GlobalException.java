package com.shenkong.util;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/11  12:16
 * @Version: 1.0
 */
@RestControllerAdvice
public class GlobalException {


    @ExceptionHandler(RuntimeException.class)
    public Result<Object> unth(Exception e){
        return Result.error(e.getMessage());
    }
}