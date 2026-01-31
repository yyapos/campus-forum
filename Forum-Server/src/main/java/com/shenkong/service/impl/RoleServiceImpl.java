package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RoleDao;
import com.shenkong.dao.RoleMenuDao;
import com.shenkong.dto.RoleDTO;
import com.shenkong.dto.RoleGetDTO;
import com.shenkong.entity.Role;
import com.shenkong.entity.RoleMenu;
import com.shenkong.service.RoleService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  10:39
 * @Version: 1.0
 */
@Service
public class RoleServiceImpl implements RoleService {
    @Autowired
    private RoleDao roleDao;

    @Autowired
    private RoleMenuDao roleMenuDao;

    @Override
    public Result<IPage<Role>> roleList(RoleGetDTO roleGetDTO) {
        Page<Role> page = new Page<>(roleGetDTO.getPageNum(),roleGetDTO.getPageSize());
        LambdaQueryWrapper<Role> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(roleGetDTO.getRoleName())){
            lambdaQueryWrapper.like(Role::getRoleName,roleGetDTO.getRoleName());
        }
        if(StringUtils.hasText(roleGetDTO.getStatus())){
            lambdaQueryWrapper.eq(Role::getStatus,roleGetDTO.getStatus());
        }

        lambdaQueryWrapper.eq(Role::getDelflag, "0")
                .orderByAsc(Role::getSort);
        Page<Role> rolePage = roleDao.selectPage(page, lambdaQueryWrapper);
        List<Role> roleList = rolePage.getRecords();

        if (CollectionUtils.isEmpty(roleList)) {
            return Result.success(rolePage);
        }

        List<Integer> roleIds = roleList.stream()
                .map(Role::getRoleId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<RoleMenu> rmWrapper = new LambdaQueryWrapper<>();
        rmWrapper.in(RoleMenu::getRoleId, roleIds)
                .select(RoleMenu::getRoleId, RoleMenu::getMenuId);
        List<RoleMenu> roleMenuList = roleMenuDao.selectList(rmWrapper);

        Map<Integer, List<Integer>> roleMenuMap = roleMenuList.stream()
                .collect(Collectors.groupingBy(
                        RoleMenu::getRoleId,
                        Collectors.mapping(RoleMenu::getMenuId, Collectors.toList())
                ));

        for (Role role : roleList) {
            List<Integer> menuIds = roleMenuMap.getOrDefault(role.getRoleId(), List.of());
            role.setMenuIds(menuIds);
        }
        rolePage.setRecords(roleList);

        return Result.success(rolePage);
    }



    @Override
    public Result<Integer> insertRole(RoleDTO roleDTO) {

        Role role = new Role();
        System.out.println(roleDTO);
        BeanUtils.copyProperties(roleDTO,role);
        List<String> roleNames = roleDao.getRoleNames();
        if (roleNames.contains(roleDTO.getRoleName())){
            return Result.error("角色名称已存在");
        }
        else {
            System.out.println(role);
            this.roleDao.insert(role);
            System.out.println(11);
            System.out.println(role);
            this.roleDao.insertRoleMenu(role);
            System.out.println(2);
            return Result.success();
        }

    }

    @Override
    public Result<Integer> deleteRole(int roleId) {
        System.out.println(roleId);
        LambdaUpdateWrapper<Role> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Role::getDelflag,"1")
                .eq(Role::getRoleId,roleId);
        this.roleDao.update(lambdaUpdateWrapper);
        this.roleDao.deleteRoleMenu(roleId);
        return Result.success();
    }

    @Override
    public Result<Integer> updateRole(RoleDTO roleDTO,int roleId) {
        Role role = new Role();
        BeanUtils.copyProperties(roleDTO,role);
        role.setRoleId(roleId);
        LambdaUpdateWrapper<Role> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(roleDTO.getRoleName()!=null,Role::getRoleName,role.getRoleName())
                .set(roleDTO.getSort() != null, Role::getSort, role.getSort())
                .set(roleDTO.getStatus() != null, Role::getStatus, role.getStatus())
                .eq(Role::getRoleId,role.getRoleId());
        this.roleDao.update(lambdaUpdateWrapper);
        if (roleDTO.getMenuIds().size()!=0){
            this.roleDao.deleteRoleMenu(roleId);
            this.roleDao.insertRoleMenu(role);
        }
        return Result.success();
    }

}
