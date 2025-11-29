package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Role;
import org.springframework.stereotype.Service;


/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  10:38
 * @Version: 1.0
 */
@Service
public interface RoleService {
    IPage<Role> roleList(Integer pageNum, Integer pageSize);



}
