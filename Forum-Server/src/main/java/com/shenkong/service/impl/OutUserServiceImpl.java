package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.OutUserDao;
import com.shenkong.dto.OutUserDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.service.OutUserService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.lang.ref.WeakReference;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午2:08 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public class OutUserServiceImpl extends ServiceImpl<OutUserDao, Outuser> implements OutUserService {


    @Override
    public Result<IPage<Outuser>> getList(Integer pageIndex,Integer pageSize) {
        Page<Outuser> page = new Page<>(pageIndex,pageSize);

        LambdaQueryWrapper<Outuser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Outuser::getIsBlack,"0");
        IPage<Outuser> page1 = page(page,wrapper);
        return Result.success(page1);
    }

    @Override
    public Result<IPage<Outuser>> queryOutUser( OutUserDTO outuser) {
        Integer pageIndex = outuser.getPageIndex();
        System.out.println(pageIndex);
        Integer pageSize = outuser.getPageSize();
    Page<Outuser> page = new Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<Outuser> wrapper = new LambdaQueryWrapper<>();
        if(outuser.getOutUserName()!=null && !outuser.getOutUserName().isEmpty()){
            wrapper.like(Outuser::getOutUserName,outuser.getOutUserName());
        }
        if(outuser.getTel()!=null && !outuser.getTel().isEmpty()){
            wrapper.like(Outuser::getTel,outuser.getTel());
        }
        wrapper.eq(Outuser::getIsBlack,"0");
        Page<Outuser> page1 = page(page, wrapper);
        return Result.success(page1);
    }

    @Override
    public Result updateOutuser(Outuser outuser) {
        if (outuser == null) {
            throw new IllegalArgumentException("入参Outuser不能为空");
        }
        if(outuser.getOutUserId()==null){
            throw new IllegalArgumentException("用户id不存在，用户id为空");
        }
        Outuser outuser1 = getById(outuser.getOutUserId());
        if (outuser1 == null) {
            throw new IllegalArgumentException("用户不存在，无法执行拉黑操作");
        }
        if ("1".equals(outuser1.getIsBlack())){
            throw new IllegalArgumentException("用户已被拉黑，请勿重复操作");
        }else {
            outuser1.setIsBlack("1");
        }
        boolean b = updateById(outuser1);
        return b?Result.success():Result.error("用户拉黑操作失败，请联系管理员");
    }

    @Override
    public Result getBlackUser(Integer pageIndex, Integer pageSize) {

        Page<Outuser> page =new Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<Outuser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Outuser::getIsBlack,"1");
        Page<Outuser> page1 = page(page, wrapper);
        return Result.success(page1);
    }

    @Override
    public Result updateBlack(Outuser outuser) {
        if (outuser == null) {
            throw new IllegalArgumentException("入参Outuser不能为空");
        }
        if(outuser.getOutUserId()==null){
            throw new IllegalArgumentException("用户id不存在，用户id为空");
        }
        Outuser outuser1 = getById(outuser.getOutUserId());
        if (outuser1 == null) {
            throw new IllegalArgumentException("用户不存在，无法执行取消拉黑");
        }
        if ("0".equals(outuser1.getIsBlack())){
            throw new IllegalArgumentException("用户已被拉回，请勿重复操作");
        }else {
            outuser1.setIsBlack("0");
        }
        boolean b = updateById(outuser1);
        return b?Result.success():Result.error("用户拉回操作失败，请联系管理员");
    }

    @Override
    public Result queryBlackUser(OutUserDTO outuser) {
        Integer pageIndex = outuser.getPageIndex();
        Integer pageSize = outuser.getPageSize();
        Page<Outuser> page = new Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<Outuser> wrapper = new LambdaQueryWrapper<>();
        if(outuser.getOutUserName()!=null && !outuser.getOutUserName().isEmpty()){
            wrapper.like(Outuser::getOutUserName,outuser.getOutUserName());
        }
        if(outuser.getTel()!=null && !outuser.getTel().isEmpty()){
            wrapper.like(Outuser::getTel,outuser.getTel());
        }
        wrapper.eq(Outuser::getIsBlack,"1");
        Page<Outuser> page1 = page(page, wrapper);
        return Result.success(page1);
    }

}
