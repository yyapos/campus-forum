package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.RoleDTO;
import com.shenkong.dto.RoleGetDTO;
import com.shenkong.entity.Role;
import com.shenkong.service.RoleService;
import com.shenkong.util.Result;
import com.shenkong.vo.RoleVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  11:09
 * @Version: 1.0
 */
@RestController
@RequestMapping("/role")
public class RoleController {
    @Autowired
    private RoleService roleService;

    /**
     * 查询所有角色
     * @return
     */
    @RequestMapping("/roleList")
    public Result<IPage<Role>> roleList(
            @RequestBody RoleGetDTO roleGetDTO
            ){
        Result<IPage<Role>> iPageResult = roleService.roleList(roleGetDTO);
        return iPageResult;
    }

//    @RequestMapping("/getAll")
//    public Result<List<RoleVO>> getAll(){
//        return this.roleService.roleList();
//    }

    /**
     * 添加角色
     * @param roleDTO
     * @return
     */
    @RequestMapping("/insertRole")
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> insertRole(@RequestBody RoleDTO roleDTO){
        Result<Integer> result = this.roleService.insertRole(roleDTO);
        return result;
    }

    /**
     * 删除角色
     */
    @RequestMapping("/deleteRole")
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> deleteRole(int roleId){
        return this.roleService.deleteRole(roleId);
    }

    /**
     * 修改角色
     */
    @RequestMapping("/updateRole/{roleId}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> updateRole(@RequestBody RoleDTO roleDTO, @PathVariable("roleId") int roleId){
        this.roleService.updateRole(roleDTO,roleId);
        return Result.success();
    }

}
