package com.shenkong.exception;

import com.shenkong.util.Result;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // 明确返回HTTP 400状态码（纠正之前的403，符合参数错误的HTTP语义）
    public Result<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException e) {
        // 构造清晰的错误提示信息，提取异常中的参数名、参数类型
        String errorMsg = String.format("请求缺少必填参数：%s（参数类型：%s）",
                e.getParameterName(), e.getParameterType());
        // 调用项目已有的Result.error()方法，返回统一格式的错误响应给前端
        return Result.error(errorMsg);
    }
    // 处理商家 Token 异常
    @ExceptionHandler(MerchantTokenException.class)
    public Result<?> handleMerchantTokenException(MerchantTokenException e) {
        // 由 Spring 统一处理响应输出，避免手动操作流
        Result result = new Result();
        result.setCode(e.getCode());

        return result.error(e.getMessage());
    }
    @ExceptionHandler(PartnerTokenException.class)
    public Result<?> handlePartnerTokenException(PartnerTokenException e) {
        // 由 Spring 统一处理响应输出，避免手动操作流
        Result result = new Result();
        result.setCode(e.getCode());

        return result.error(e.getMessage());
    }
}