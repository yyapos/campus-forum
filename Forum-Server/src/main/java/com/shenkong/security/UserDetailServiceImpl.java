package com.shenkong.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.UserDao;
import com.shenkong.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/7  19:47
 * @Version: 1.0
 */
@Service
public class UserDetailServiceImpl implements UserDetailsService {
    @Autowired
    private UserDao userDao;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getAccount,username)
                .eq(User::getDelflag,"0");
        User user = userDao.selectOne(wrapper);
        if(Objects.isNull(user)){
            throw new RuntimeException("用户名或密码错误");
        }
        //查询对应权限信息
        UserLogin userLogin =  new UserLogin(user);
        return userLogin;
    }
}
