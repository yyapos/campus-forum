package com.shenkong.security;

import com.shenkong.entity.User;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

/**
 * @Author 写你的名字
 * @Date 2025/12/29 下午7:59 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/permission")
public class RefreshController {
    @Autowired
    private PermissionsRefreshService prs;
    @PostMapping("/refresh")
    public Result refreshPermissions(){
        UserLogin userL = (UserLogin)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if(Objects.isNull(userL)){
            throw new RuntimeException("当前用户未登录，无法刷新权限");
        }
        User user = userL.getUser();
        Integer userId = user.getUserId();
        Result result = prs.refreshUserPermission(userId, user);
        return Result.success(result);
    }
}
