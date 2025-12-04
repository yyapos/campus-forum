package com.shenkong.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.UserDao;
import com.shenkong.security.UserDetailServiceImpl;
import com.shenkong.security.UserLogin;
import com.shenkong.util.JwtHelper;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import com.shenkong.entity.User;
import io.lettuce.core.RedisException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import com.shenkong.service.UserLoginService;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Author 写你的名字
 * @Date 2025/11/28 上午11:55 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public class UserLoginServiceImpl extends ServiceImpl<UserDao, User> implements UserLoginService {
    @Autowired
    private JwtHelper jwtHelper;

    @Autowired
    private UserDetailServiceImpl userDetailService;
    @Autowired
    private UserDao userDao;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public Result login(User user) {
        if (user == null || user.getAccount() == null || user.getPwd() == null) {
            return Result.error("账号或密码不能为空");
        }

        try {

            UsernamePasswordAuthenticationToken authenticationToken =
                    UsernamePasswordAuthenticationToken.unauthenticated(
                            user.getAccount(),
                            user.getPwd()
                    );


            Authentication authentication = authenticationManager.authenticate(authenticationToken);


            if (Objects.isNull(authentication) || !authentication.isAuthenticated()) {
                throw new RuntimeException("登录认证失败，请检查账号密码");
            }


            UserLogin userLogin = (UserLogin) authentication.getPrincipal();
            User loginUser = userLogin.getUser();
            Integer userId = loginUser.getUserId();
            String account = loginUser.getAccount();

            // 生成JWT令牌（包含用户ID和账号，过期时间7200秒=2小时）
            String token = jwtHelper.createToken(userId, account);

            String redisKey = "login:user:" + userId;
            try {
                redisUtil.setValueEx(redisKey, userLogin, 7200);
                System.out.println("redis存储登录状态成功");
                int updateLastLoginTime = userDao.updateLastLoginTime(userId);
                if(updateLastLoginTime>0){
                    System.out.println("用户["+account+"]登录时间更新成功");
                }else {
                    System.out.println("用户["+account+"]登录时间更新失败");
                }
            } catch (RedisException e) {
                System.out.println("Redis存储登录状态失败");

                throw new RuntimeException("登录状态存储异常，请稍后重试");
            }
            UserDetails userDetails = this.userDetailService.loadUserByUsername(userLogin.getUsername());

            // 8. 构建返回结果（包含令牌和过期时间）
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("token", token);
            resultMap.put("user",userDetails);
            resultMap.put("expireTime", 7200); // 单位：秒
            return Result.success(resultMap);

        } catch (UsernameNotFoundException e) {
            return Result.error("账号不存在");
        } catch (BadCredentialsException e) {
            return Result.error("密码错误");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("登录异常，请联系管理员");
        }
    }


    @Override
    public Result logout() {

            // 1. 获取SecurityContext中的认证信息（增加空指针判断）
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (Objects.isNull(authentication) || Objects.isNull(authentication.getPrincipal())) {
                System.out.println("登出失败：当前无登录用户");
                return Result.error("未登录，无需登出");
            }

            // 2. 校验认证主体类型（避免强转失败）
            if (!(authentication.getPrincipal() instanceof UserLogin userLogin)) {
                System.out.println("登出异常：认证主体类型错误");
                SecurityContextHolder.clearContext();
                return Result.error("登出异常，认证信息无效");
            }

            User loginUser = userLogin.getUser();
            if (Objects.isNull(loginUser) || Objects.isNull(loginUser.getUserId())) {
                log.error("登出异常：用户信息或用户ID为空");
                SecurityContextHolder.clearContext();
                return Result.error("登出异常，用户信息无效");
            }
            Integer userId = userLogin.getUser().getUserId();
            boolean b = redisUtil.delKey("login:user:" + userId);
            if (b) {
                System.out.println("用户注销成功");
                return Result.success();


            } else {
                System.out.println("注销失败，联系客服");
                return Result.error("注销失败");
            }

    }
}
