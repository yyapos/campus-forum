package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.RoleDTO;
import com.shenkong.entity.Role;
import com.shenkong.util.Result;
import com.shenkong.vo.RoleVO;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/11/29  10:38
 * @Version: 1.0
 */
@Service
public interface RoleService {
    Result<IPage<Role>> roleList(Integer pageNum, Integer pageSize);

    Result<Integer> insertRole(RoleDTO roleDTO);

    Result<Integer> deleteRole(int roleId);

    Result<Integer> updateRole(RoleDTO roleDTO,int roleId);

//    Result<List<RoleVO>> roleList();
    Result<IPage<Role>> roleGetType(Integer pageNum,Integer pageSize,RoleDTO roleDTO);

}
