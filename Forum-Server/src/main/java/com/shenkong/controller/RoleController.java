package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.RoleDTO;
import com.shenkong.entity.Role;
import com.shenkong.service.RoleService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
    @RequestMapping("/roleList")
    public Result<IPage<Role>> roleList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ){
        IPage<Role> roleIPage = roleService.roleList(pageNum, pageSize);
        return Result.success(roleIPage);
    }

//    @RequestMapping("/insertRole")
//    @Transactional(rollbackFor = Exception.class)
//    public Result<Integer> insertRole(RoleDTO roleDTO){
//
//    }
}
