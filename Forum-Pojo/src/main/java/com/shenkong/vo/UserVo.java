package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.shenkong.entity.UserRole;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/11/29 下午2:19 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class UserVo {
    private Integer userId;
    /**
     * 头像
     */
    private String avatar;
    /**
     * 账号
     */
    private String account;

    /**
     * 联系方式
     */
    private String tel;
    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    /**
     * 注册时间
     */
    private LocalDateTime registerTime;

    private List<Integer> roleId;
}
