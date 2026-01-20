package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.RoleDao;
import com.shenkong.dao.UserDao;
import com.shenkong.dao.UserRoleDao;
import com.shenkong.dto.UserDTO;
import com.shenkong.dto.UserUpdateDTO;
import com.shenkong.entity.Role;
import com.shenkong.entity.User;
import com.shenkong.entity.UserRole;
import com.shenkong.service.UserService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.UserVo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author 写你的名字
 * @Date 2025/11/29 下午2:17 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class UserServiceImpl extends ServiceImpl<UserDao, User> implements UserService {

    @Autowired
    private FileUploadUtil fileUploadUtil;
    @Autowired
    private RoleDao roleDao;
    @Autowired
    private UserRoleDao userRoleDao;
    @Autowired
    private UserDao userDao;
    @Value("${file.upload.default-avatar}")
    private String defaultAvatar;
    @Override
    public IPage<UserVo> userPageList(Integer pageIndex, Integer pageSize) {
        Page<User> userPage = new Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<User>()
                .eq(User::getDelflag, "0")
                .ne(User::getAccount,"root")
                .orderByDesc(User::getRegisterTime);
        IPage<User> userResultPage =page(userPage, queryWrapper);
        List<User> users = userResultPage.getRecords();
        List<Integer> userIds = users.stream().map(User::getUserId).collect(Collectors.toList());
        List<UserRole> userRoles = userRoleDao.selectRoleIdByUserIds(userIds);
        Map<Integer, List<Integer>> listMap = userRoles.stream().collect(Collectors.groupingBy(UserRole::getUserId, Collectors.mapping(UserRole::getRoleId, Collectors.toList())));

        List<UserVo> collect = userResultPage.getRecords().stream()
                .map(user -> {
                    UserVo userVo = new UserVo();
                    BeanUtils.copyProperties(user,userVo);
                    userVo.setRoleId(listMap.getOrDefault(user.getUserId(), Collections.emptyList()));
                    return userVo;
                }) // 调用下方转换方法
                .collect(Collectors.toList());

        Page<UserVo> userVoPage = new Page<>();
        userVoPage.setRecords(collect);
        userVoPage.setCurrent(userResultPage.getCurrent());
        userVoPage.setSize(userResultPage.getSize());
        userVoPage.setTotal(userResultPage.getTotal());
       return userVoPage;

    }

    @Override
    public User addUserByUser(UserDTO userDTO) throws IOException {
        boolean exists = this.lambdaQuery().eq(User::getAccount, userDTO.getAccount())
                .exists();
        if(exists){
            throw new IllegalArgumentException("用户名已存在");
        }
        //上传头像
        String avatar = fileUploadUtil.uploadAvatar(userDTO.getAvatar());
        if(userDTO.getAvatar()==null){
            avatar =defaultAvatar;
        }
        //处理密码
        String tel = userDTO.getTel();
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getDelflag,"0").eq(User::getTel,tel);
        User user1 = getOne(queryWrapper);
        if(user1!=null){
            throw new IllegalArgumentException("手机号已重复");
        }
        if(tel.length()<6){
            throw new IllegalArgumentException("手机号长度不足6位无法生成初始密码");
        }
        String originPwd = tel.substring(tel.length()-6);
        //转换DTD为实体类
        User user = new User();
        BeanUtils.copyProperties(userDTO,user);
        // 设置密码
        user.setPwd(originPwd);
        user.setAvatar(avatar);
        user.setRegisterTime(LocalDateTime.now());
        user.setDelflag("0");
        boolean save = save(user);
        if(save){
            System.out.println("用户["+user.getAccount()+"]初始密码："+originPwd);
        }else{
            throw new RuntimeException("添加异常");
        }
        //保存用户角色关联关系
        Integer roleId = userDTO.getRoleId();
        if(roleId!=null){
            Role role = roleDao.selectById(roleId);
            if(role==null || "1".equals(role.getDelflag())){
                throw new IllegalArgumentException("选择的角儿不存在或已删除");
            }
            UserRole userRole = new UserRole();
            userRole.setUserId(user.getUserId());
            userRole.setRoleId(roleId);
            userRoleDao.insert(userRole);
        }else {
            throw new IllegalArgumentException("请选择用户角色");
        }
        return user;
    }

    @Override
    public List<Role> getAllRole() {
        LambdaQueryWrapper<Role> eq = new LambdaQueryWrapper<Role>().eq(Role::getDelflag, "0");
        List<Role> roles = roleDao.selectList(eq);
            return roles;
    }

    @Override
    public IPage<UserVo> queryUser(Integer pageIndex, Integer pageSize, String keyword) {
        Page<User> page = new Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getDelflag, "0");
        String likeKeyWord = "%" + keyword.trim() + "%";
        if(keyword!=null && !keyword.trim().isEmpty()) {


                    wrapper.like(User::getTel, likeKeyWord)
                    .or()
                    .like(User::getAccount, likeKeyWord);
        }
            IPage<User> page1 = userDao.selectPage(page, wrapper);
                    List<UserVo> userVos = page1.getRecords().stream()
                            .map(user->{
                                UserVo userVo = new UserVo();
                                BeanUtils.copyProperties(user,userVo);
                                return userVo;
                            }).collect(Collectors.toList());

                    return new Page<UserVo>(
                            page1.getCurrent(),
                            page1.getSize(),
                            page1.getTotal()
                    ).setRecords(userVos);


    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public Result updateUser(UserUpdateDTO userUpdateDTO) throws IOException {
        Integer userId = userUpdateDTO.getUserId();
        if(userId==null){
            throw new RuntimeException("用户id为空,用户不存在");
        }
        User updateUser = new User();
        updateUser.setUserId(userId);
        if(StringUtils.hasText(userUpdateDTO.getAccount())){
            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(User::getAccount,userUpdateDTO.getAccount())
                    .ne(User::getUserId,userId)
                    .eq(User::getDelflag,"0");
            if(count(wrapper)>0){
                Result.error("账号已存在，请更换");
                throw new RuntimeException("账号已存在");
            }
            updateUser.setAccount(userUpdateDTO.getAccount());
        }
        if(StringUtils.hasText(userUpdateDTO.getTel())){
            updateUser.setTel(userUpdateDTO.getTel());
        }
        if(StringUtils.hasText(userUpdateDTO.getPwd())){
            updateUser.setPwd(userUpdateDTO.getPwd());
        }
        if(userUpdateDTO.getAvatar()!=null && !userUpdateDTO.getAvatar().isEmpty()){
            String newAvatar = fileUploadUtil.uploadAvatar(userUpdateDTO.getAvatar());
            updateUser.setAvatar(newAvatar);
        }
        boolean s = updateById(updateUser);
        if(!s){
            throw new RuntimeException("用户基础信息更新失败");
        }
        if(userUpdateDTO.getRoleId()!=null){
            Role role = roleDao.selectById(userUpdateDTO.getRoleId());
            if(role==null || role.getDelflag().equals("1")){
               throw new RuntimeException("选择的角色不存在或已经删除");
            }
            LambdaQueryWrapper<UserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(UserRole::getUserId,userId);
            int delete = userRoleDao.delete(wrapper);
            if(delete>0){
                System.out.println("已删除原角色关联");
            }
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(userUpdateDTO.getRoleId());
            int insert = userRoleDao.insert(userRole);
            if(insert>0){
                Role role1 = roleDao.selectById(userUpdateDTO.getRoleId());
                String roleName = role1.getRoleName();
                System.out.println("已更换角色为:"+roleName);
            }

        }
        return Result.success();
    }

    @Override
    public Result deleteUser(UserUpdateDTO deleteDTO) {
        if(deleteDTO.getUserId()==null){
            throw new RuntimeException("用户id为空");
        }
        Integer userId = deleteDTO.getUserId();
        User deleteUser = getById(userId);
        if(deleteUser==null){
            throw new RuntimeException("用户不存在");
        }
        if(deleteUser.getDelflag()=="1"){
            return Result.error("用户已被删除，请勿重复操作");
        }
        deleteUser.setDelflag("1");
        boolean b = updateById(deleteUser);
        if(!b){
            throw new RuntimeException("软删除失败");
        }
        LambdaQueryWrapper<UserRole> userRoleLambdaQueryWrapper = new LambdaQueryWrapper<>();
        userRoleLambdaQueryWrapper.eq(UserRole::getUserId,userId);
        int delete = userRoleDao.delete(userRoleLambdaQueryWrapper);
        if(delete<=0){
            throw new RuntimeException("用户无角色关联记录");
        }else {
            System.out.println("删除一位有志者");
        }
        return Result.success();
    }

    @Override
    public Result resetPwd(UserUpdateDTO resetDTO) {
        Integer userId = resetDTO.getUserId();
        if(userId==null){
            throw new RuntimeException("用户id为空");
        }
        User resetUser = getById(userId);
        String tel = resetUser.getTel();
        String newPwd = tel.substring(tel.length()-6);
        resetUser.setPwd(newPwd);
        boolean b = updateById(resetUser);
        if(!b){
            return Result.error("密码重置失败");
        }

        return Result.success();
    }

}
