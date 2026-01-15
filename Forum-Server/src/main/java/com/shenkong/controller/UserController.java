package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RoleDao;
import com.shenkong.dao.UserRoleDao;
import com.shenkong.dto.UserDTO;
import com.shenkong.dto.UserUpdateDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.entity.Role;
import com.shenkong.entity.User;
import com.shenkong.entity.UserRole;
import com.shenkong.service.UserService;
import com.shenkong.util.Result;
import com.shenkong.vo.UserVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author 写你的名字
 * @Date 2025/11/29 下午2:16 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/user")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private RoleDao roleDao;
    @Autowired
    private UserRoleDao userRoleDao;

    @GetMapping("/list")
//    @PreAuthorize("@ss.hasPermissions('sys:mana:user')")
    public Result<IPage<UserVo>> getUserList(
            @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,
            @RequestParam(value = "pageSize",defaultValue = "5") Integer pageSize
    ){
        IPage<UserVo> userVoIPage = userService.userPageList(pageIndex, pageSize);
        return Result.success(userVoIPage);
    }
    @GetMapping("/role")
//    @PreAuthorize("@ss.hasPermissions('btn:user:insert')")
    public Result getAllRole(){
        List<Role> allRole = userService.getAllRole();
        return  Result.success(allRole);
    }
    @PostMapping("/insert")
//    @PreAuthorize("@ss.hasPermissions('btn:user:insert')")
    public Result addUser(
            @Validated @RequestPart("userDTO")UserDTO userDTO,
            @RequestPart(value = "avatar",required = false)MultipartFile avatar){
            try {
                Result result = new Result();
                userDTO.setAvatar(avatar);
                User user = userService.addUserByUser(userDTO);
                UserVo userVo = new UserVo();
                BeanUtils.copyProperties(user,userVo);
//                UserRole userRole = userRoleDao.selectById(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, user.getUserId()));
                String msg = String.format("用户【%s】添加成功，初始密码为手机号后六位：%s",
                        user.getAccount(), user.getTel().substring(user.getTel().length() - 6));
                result.setCode(200);
                result.setMsg(msg);
                result.setData(userVo);
                return result;
            }catch (IllegalArgumentException e){
                return Result.error(e.getMessage());
            } catch (IOException e) {
               return Result.error("头像上传失败");
            }catch (RuntimeException e){
                e.printStackTrace();
                return Result.error("添加用户失败");
            }catch (Exception e){
                log.error("用户添加未知异常",e);
                return Result.error("系统异常，联系管理员");
            }
    }
    @GetMapping("/query")
//    @PreAuthorize("@ss.hasPermissions('btn:user:query')")

    public Result queryUser(@RequestParam(value = "pageIndex" ,defaultValue = "1") Integer pageIndex,
                            @RequestParam(value="pageSize",defaultValue = "5") Integer pageSize,
                            @RequestParam(value = "keyword" ,required = false) String keyword){
        IPage<UserVo> userVoIPage = userService.queryUser(pageIndex, pageSize, keyword);
        return Result.success(userVoIPage);
    }
    @GetMapping("/queryById")
    public Result queryId(@RequestParam Integer userId){
        LambdaQueryWrapper<User> outUser = new LambdaQueryWrapper<>();
        outUser.eq(User::getDelflag,"0").eq(User::getUserId,userId);
        User one = userService.getOne(outUser);
        List<Integer> uses = new ArrayList<>();
        uses.add(userId);
        List<UserRole> userRoles = userRoleDao.selectRoleIdByUserIds(uses);
        Map<Integer, List<Integer>> listMap = userRoles.stream().collect(Collectors.groupingBy(UserRole::getUserId, Collectors.mapping(UserRole::getRoleId, Collectors.toList())));

        UserVo user = new UserVo();
        BeanUtils.copyProperties(one,user);
        user.setRoleId(listMap.getOrDefault(user.getUserId(), Collections.emptyList()));
        return Result.success(user);
    }
    @PutMapping("/update")
//    @PreAuthorize("@ss.hasPermissions('btn:user:update')")
    public Result updateUser(@Validated @RequestPart(value = "userDTO") UserUpdateDTO userUpdateDTO,
                                @RequestPart(value = "avatar",required = false) MultipartFile avatar) throws IOException {
        userUpdateDTO.setAvatar(avatar);
        return userService.updateUser(userUpdateDTO);

    }
    @DeleteMapping("/delete")
//    @PreAuthorize("@ss.hasPermissions('btn:user:delete')")
    public Result deleteUser(@RequestBody UserUpdateDTO deleteDTO){
        try {
            Result result = userService.deleteUser(deleteDTO);
            return result;
        } catch (Exception e) {
            log.error("删除用户失败（userId={}）", deleteDTO.getUserId(), e);
            return Result.error("删除用户失败：" + e.getMessage());
        }
    }
    @PutMapping("/reset")
//    @PreAuthorize("@ss.hasPermissions('btn:user:reset')")
    public Result resetUser(@RequestBody UserUpdateDTO resetDTO){
      return userService.resetPwd(resetDTO);
    }

}
