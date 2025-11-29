package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RoleDao;
import com.shenkong.service.RoleService;
import com.shenkong.entity.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    public IPage<Role> roleList(Integer pageNum, Integer pageSize) {
        Page<Role> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Role> lambdaQueryWrapper  = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(Role::getDelflag,"0");

        Page<Role> rolePage = roleDao.selectPage(page, lambdaQueryWrapper);
        
        return rolePage;
    }
}
