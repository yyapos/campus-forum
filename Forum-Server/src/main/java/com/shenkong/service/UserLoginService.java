package com.shenkong.service;

import com.shenkong.util.Result;
import com.shenkong.entity.User;

/**
 * @Author 写你的名字
 * @Date 2025/11/28 上午11:32 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
public interface UserLoginService {
    Result login(User user);
    Result logout();
}
