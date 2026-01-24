package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ActivityDao;
import com.shenkong.dao.ActivitydetailsDao;
import com.shenkong.entity.Activitydetails;
import com.shenkong.entity.Goods;
import com.shenkong.service.ActivitydetailsService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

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

    @Autowired
    private ActivityDao activityDao;

    @Override
    public Result<IPage<Activitydetails>> showActivitydetails(Integer pageNum, Integer pageSize, String tel, String joinName, Integer id) {
        Page<Activitydetails> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activitydetails> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Activitydetails::getStatus, 1);
        if (StringUtils.hasText(joinName)) {
            queryWrapper.like(Activitydetails::getJoinName, joinName);
        }
        if (StringUtils.hasText(tel)) {
            queryWrapper.like(Activitydetails::getTel, tel);

        }
        queryWrapper.eq(Activitydetails::getActivityId, id);


        IPage<Activitydetails> activitydetailsIPage = activitydetailsDao.selectPage(page, queryWrapper);
        List<Activitydetails> records = activitydetailsIPage.getRecords();
        records.forEach(record -> {
            Integer playeramount = activityDao.selectAmount(record.getActivityId());
            record.setPlayeramount(playeramount);
        });
        return Result.success(activitydetailsIPage);

    }

    @Override
    public Integer likeActivity(Integer id, Integer userId) {
        if (id == null || userId == null) {
            return 0;
        }
        activitydetailsDao.likeActivity(id);
        activitydetailsDao.addLikeMessage(id, userId);
        return 1;
    }

    @Override
    public Integer unlikeActivity(Integer id, Integer userId) {
        if (id == null || userId == null) {
            return 0;
        }
        activitydetailsDao.unlikeActivity(id);
        activitydetailsDao.addunLikeMessage(id, userId);
        return 1;
    }

    @Override
    public Integer joinActivity(Activitydetails activitydetails) {
        return this.activitydetailsDao.insert(activitydetails);
    }

    @Override
    public Integer reviewActivityJoiner(Integer id, Integer userId, Integer status) {
        return this.activitydetailsDao.updateReviewStatus(id, userId, status);
    }

    @Override
    public Result<IPage<Activitydetails>> showActivityJoiner(Integer pageNum, Integer pageSize, Integer activityId) {
        Page<Activitydetails> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activitydetails> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Activitydetails::getActivityId, activityId);
        queryWrapper.eq(Activitydetails::getStatus, 0);
        IPage<Activitydetails> activitydetailsIPage = activitydetailsDao.selectPage(page, queryWrapper);
        return Result.success(activitydetailsIPage);
    }
}
