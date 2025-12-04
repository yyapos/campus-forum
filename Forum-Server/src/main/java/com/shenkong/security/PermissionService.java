package com.shenkong.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.MenuDao;
import com.shenkong.entity.Menu;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/3 下午7:57 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service("ss")
public class PermissionService {


    public  boolean hasPermissions(String permissions){
        UserLogin userLogin = (UserLogin)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<String> permissionList = userLogin.getPermissionList();
        return permissionList.contains(permissions) || permissionList.contains("*:*:*");

    }

}
