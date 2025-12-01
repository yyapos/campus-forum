package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.UserDTO;
import com.shenkong.dto.UserUpdateDTO;
import com.shenkong.entity.Role;
import com.shenkong.entity.User;
import com.shenkong.util.Result;
import com.shenkong.vo.UserVo;

import java.io.IOException;
import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/11/29 下午2:17 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
public interface UserService extends IService<User> {
   IPage<UserVo> userPageList(Integer pageIndex,Integer pageSize);
   User addUserByUser(UserDTO userDTO) throws IOException;
   List<Role> getAllRole();

   IPage<UserVo> queryUser(Integer pageIndex,Integer pageSize,String keyword);
   Result updateUser(UserUpdateDTO userUpdateDTO) throws IOException;

   Result deleteUser(UserUpdateDTO deleteDTO);

   Result resetPwd(UserUpdateDTO resetDTO);
}
