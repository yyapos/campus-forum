package com.shenkong.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.MenuDao;
import com.shenkong.dao.UserDao;
import com.shenkong.dao.UserRoleDao;
import com.shenkong.entity.Role;
import com.shenkong.entity.User;
import com.shenkong.entity.UserRole;
import com.shenkong.service.MenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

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
    @Autowired
    private MenuDao menuDao;
    @Autowired
    private UserRoleDao userRoleDao;
    @Autowired
    private MenuService menuService;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getAccount,username)
                .eq(User::getDelflag,"0");
        User user = userDao.selectOne(wrapper);
        if(Objects.isNull(user)){
            throw new UsernameNotFoundException("用户名或密码错误,用户不存在");
        }
        //查询用户绑定的所有角色
        LambdaQueryWrapper<UserRole> userRoleWrapper = new LambdaQueryWrapper<>();
        userRoleWrapper.eq(UserRole::getUserId, user.getUserId());
        List<UserRole> userRoles = userRoleDao.selectList(userRoleWrapper);


        if (CollectionUtils.isEmpty(userRoles)) {
            throw new UsernameNotFoundException("用户未分配角色，无访问权限");
        }



        List<Integer> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (roleIds.isEmpty()) {
            throw new UsernameNotFoundException("用户角色配置异常");
        }

        List<String> allPerms = new ArrayList<>();
        //查询角色对应的菜单id
        List<Integer> menuIds = menuDao.selectMenuIdsByRoleIds(roleIds);
        System.out.println("角色关联的menuId列表：" + menuIds);
        if (!CollectionUtils.isEmpty(menuIds)) {
            List<String> menuPermissions = menuService.selectMenuPermsByMenuId(menuIds);
            System.out.println("加载的所有权限：" + menuPermissions);
            // 添加到allPerms里合体
            allPerms.addAll(menuPermissions);
        }
//

        UserLogin userLogin =  new UserLogin(user,allPerms);
        System.out.println("用户详情加载完成"+username);
        return userLogin;
    }
}
