package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ActivityDao;
import com.shenkong.entity.Activity;
import com.shenkong.entity.Post;
import com.shenkong.service.ActivityService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  15:11
 * @Version: 1.0
 */
@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityDao activityDao;
    @Override
    public Result<Integer> addActivity(Activity activity) {
        int insert = this.activityDao.insert(activity);
        return Result.success(insert);
    }

    @Override
    public Result<IPage<Activity>> showAllActivity(Integer pageNum, Integer  pageSize) {
        Page<Activity> page = new Page<>();
        LambdaQueryWrapper<Activity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Activity::getDelflag,"0");
        Page<Activity> page1 = this.activityDao.selectPage(page, lambdaQueryWrapper);
        return Result.success(page1);

    }

    @Override
    public Result<Integer> updateActivity(Activity activity) {
        System.out.println(activity);
        LambdaUpdateWrapper<Activity> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(activity.getActivityTitle()!=null,Activity::getActivityTitle,activity.getActivityTitle())
                .set(activity.getApplyStartTime()!=null,Activity::getApplyStartTime,activity.getApplyStartTime())
                .set(activity.getApplyEndTime()!=null,Activity::getApplyEndTime,activity.getApplyEndTime() )
                .set(activity.getActivityContent()!=null,Activity::getActivityContent,activity.getActivityContent())
                .set(activity.getSchoolId()!=null,Activity::getSchoolId,activity.getSchoolId())
                .set(activity.getIsShow()!=null,Activity::getIsShow,activity.getIsShow())
                .set(StringUtils.hasText(activity.getStatus()),Activity::getStatus,activity.getStatus())
                .set(StringUtils.hasText(activity.getDelflag()),Activity::getDelflag,activity.getDelflag())
                .eq(Activity::getActivityId,activity.getActivityId());
        int update = this.activityDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Result<Activity> selectOneActivity(Integer id) {
        Activity activity = this.activityDao.selectOneActivity(id);
        return Result.success(activity);
    }
}
