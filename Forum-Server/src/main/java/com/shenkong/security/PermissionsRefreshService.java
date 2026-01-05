package com.shenkong.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.beust.ah.A;
import com.shenkong.dao.MenuDao;
import com.shenkong.dao.UserRoleDao;
import com.shenkong.entity.Menu;
import com.shenkong.entity.User;
import com.shenkong.entity.UserRole;
import com.shenkong.service.MenuService;
import com.shenkong.util.RedisUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.MenuVO;
import com.shenkong.vo.RefreshVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author 写你的名字
 * @Date 2025/12/29 下午7:44 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public class PermissionsRefreshService {
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private UserRoleDao userRoleDao;
    @Autowired
    private MenuDao menuDao;
    @Autowired
    private MenuService menuService;
    public Result refreshUserPermission(Integer userId, User user){
        LambdaQueryWrapper<UserRole> userRoleLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userRoleLambdaQueryWrapper.eq(UserRole::getUserId,userId);
        List<UserRole> userRoles = userRoleDao.selectList(userRoleLambdaQueryWrapper);
        List<Integer> roleIds = userRoles.stream().map(UserRole::getRoleId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Integer> menuIds = menuDao.selectMenuIdsByRoleIds(roleIds);
        List<String> allPermissions = new ArrayList<>();
        List<RefreshVO> menuVOList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(menuIds)){
            List<String> menuPermissions = menuService.selectMenuPermsByMenuId(menuIds);
            List<RefreshVO> menuListBymenuIds = menuDao.getMenuNameByIds(menuIds);
            menuVOList.addAll(menuListBymenuIds);
            allPermissions.addAll(menuPermissions);
        }
        UserLogin userLogin = new UserLogin(user,allPermissions);
        String redisKey = "login:user:" + userId;
        redisUtil.setValue(redisKey,userLogin);
        List<SimpleGrantedAuthority> newAuthorities = userLogin.getPermissionList().stream().filter(StringUtils::hasText).map(SimpleGrantedAuthority::new)
                .collect(Collectors.toList());
        UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(userLogin,null,newAuthorities);
        SecurityContextHolder.getContext().setAuthentication(newAuth);
        return Result.success(menuVOList);
    }
}
