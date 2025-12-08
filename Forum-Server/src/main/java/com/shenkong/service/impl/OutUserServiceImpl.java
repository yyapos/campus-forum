package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.OutUserDao;
import com.shenkong.entity.Outuser;
import com.shenkong.service.OutUserService;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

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
}
