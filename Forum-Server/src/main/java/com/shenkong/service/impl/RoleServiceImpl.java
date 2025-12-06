package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RoleDao;
import com.shenkong.dto.RoleDTO;
import com.shenkong.entity.Role;
import com.shenkong.service.RoleService;
import com.shenkong.util.Result;
import com.shenkong.vo.RoleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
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


    @Override
    public Result<IPage<Role>> roleList(Integer pageNum, Integer pageSize) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> lambdaQueryWrapper  = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(Role::getDelflag, "0")
                .orderByAsc(Role::getSort);
        Page<Role> rolePage = roleDao.selectPage(page, lambdaQueryWrapper);


        return Result.success(rolePage);
    }

//    @Override
//    public Result<List<RoleVO>> roleList() {
//        LambdaQueryWrapper<Role> lambdaQueryWrapper = new LambdaQueryWrapper<>();
//        lambdaQueryWrapper.eq(Role::getDelflag, "0")
//                .orderByAsc(Role::getSort);
//
//        List<Role> roleList = roleDao.selectList(lambdaQueryWrapper);
//
//
//
//        List<RoleVO> roleVOList = roleList.stream()
//                .map(role -> {
//                    RoleVO roleVO = new RoleVO();
//                    BeanUtils.copyProperties(role, roleVO);
//                    return roleVO;
//                })
//                .collect(Collectors.toList());
//
//        return Result.success(roleVOList);
//    }



    @Override
    public Result<Integer> insertRole(RoleDTO roleDTO) {

        Role role = new Role();
        BeanUtils.copyProperties(roleDTO,role);

        System.out.println(role);
        this.roleDao.insert(role);
        this.roleDao.insertRoleMenu(role);
        return Result.success();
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
        if (roleDTO.getMenuId().length!=0){
            this.roleDao.deleteRoleMenu(roleId);
            this.roleDao.insertRoleMenu(role);
        }
        return Result.success();
    }

    @Override
    public Result<IPage<Role>> roleGetType(Integer pageNum, Integer pageSize, RoleDTO roleDTO) {
        // 1. 初始化分页对象
        Page<Role> page = new Page<>(pageNum, pageSize);

        // 2. 提取查询条件（空值判断优化）
        String roleName = roleDTO.getRoleName();
        String status = roleDTO.getStatus();

        // 3. 构建组合查询条件（仅非空条件才加入）
        LambdaQueryWrapper<Role> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        // 基础条件：未删除
        lambdaQueryWrapper.eq(Role::getDelflag, "0");

        // 条件1：角色名称模糊匹配（非空才加）
        if (StringUtils.hasText(roleName)) {
            lambdaQueryWrapper.like(Role::getRoleName, roleName);
        }

        // 条件2：状态精确匹配（非空才加）
        if (StringUtils.hasText(status)) {
            lambdaQueryWrapper.eq(Role::getStatus, status);
        }

        // 排序规则
        lambdaQueryWrapper.orderByAsc(Role::getSort);

        // 4. 执行查询
        Page<Role> page1 = this.roleDao.selectPage(page, lambdaQueryWrapper);

        // 5. 无匹配数据则返回空分页（total=0，records=空列表）
        if (page1.getRecords() == null || page1.getRecords().isEmpty()) {
            page1.setRecords(Collections.emptyList());
            page1.setTotal(0);
        }

        return Result.success(page1);
    }
}
