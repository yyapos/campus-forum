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
        LambdaQueryWrapper<Role> eq = lambdaQueryWrapper.eq(Role::getDelflag, "0")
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
    public Result<IPage<Role>> roleGetType(Integer pageNum, Integer pageSize,RoleDTO roleDTO) {
        Page<Role> page = new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<Role> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(roleDTO.getRoleName()!=null && !roleDTO.getRoleName().equals("")){
            lambdaQueryWrapper.like(Role::getRoleName,roleDTO.getRoleName());
        }
        if(roleDTO.getStatus()!=null && !roleDTO.getStatus().equals("")){
            lambdaQueryWrapper.eq(Role::getStatus,roleDTO.getStatus());
        }
        lambdaQueryWrapper.eq(Role::getDelflag,"0")
                .orderByAsc(Role::getSort);
        Page<Role> page1 = this.roleDao.selectPage(page, lambdaQueryWrapper);
        return Result.success(page1);
    }
}
