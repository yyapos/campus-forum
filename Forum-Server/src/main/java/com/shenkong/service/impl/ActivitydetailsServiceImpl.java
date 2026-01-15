package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ActivitydetailsDao;
import com.shenkong.entity.Activitydetails;
import com.shenkong.entity.Goods;
import com.shenkong.service.ActivitydetailsService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:21
 * @Version: 1.0
 */
@Service
public class ActivitydetailsServiceImpl implements ActivitydetailsService {

    @Autowired
    private ActivitydetailsDao activitydetailsDao;
    @Override
    public Result<IPage<Activitydetails>> showActivitydetails(Integer pageNum, Integer pageSize, String tel, String joinName,Integer id) {
        Page<Activitydetails> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activitydetails> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(joinName)) {
            queryWrapper.like(Activitydetails::getJoinName, joinName);
        }
        if (StringUtils.hasText(tel)){
            queryWrapper.like(Activitydetails::getTel,tel);

        }
        queryWrapper.eq(Activitydetails::getActivityId,id);



        IPage<Activitydetails> activitydetailsIPage =activitydetailsDao .selectPage(page, queryWrapper);
        return Result.success(activitydetailsIPage);

    }
}
