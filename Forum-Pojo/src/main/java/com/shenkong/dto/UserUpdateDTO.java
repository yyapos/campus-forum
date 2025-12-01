package com.shenkong.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author 写你的名字
 * @Date 2025/12/1 下午2:34 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class UserUpdateDTO {
    @NotNull(message = "用户Id不能为空")
    private Integer userId;
    private String pwd;
    private String account;

    @Length(min = 6, max = 11, message = "手机号长度必须为6-11位")
    private String tel;
    private MultipartFile avatar;
    /**
     * 用户身份Id
     */
    private Integer roleId;
}
