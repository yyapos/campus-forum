package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ActivityDao;
import com.shenkong.entity.Activity;
import com.shenkong.entity.Activitydetails;
import com.shenkong.service.ActivityPictureService;
import com.shenkong.service.ActivityService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ActivityServiceImpl implements ActivityService {
    @Autowired
    private ActivityDao activityDao;
    // 新增：注入活动图片服务
    @Autowired
    private ActivityPictureService activityPictureService;

    // 改造：新增活动+关联图片（加事务）
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Integer> addActivity(Activity activity) {
        // 原有逻辑：填充默认值
        if (activity.getCreateTime() == null) activity.setCreateTime(LocalDateTime.now());
        if (!StringUtils.hasText(activity.getDelflag())) activity.setDelflag("0");
        if (!StringUtils.hasText(activity.getStatus())) activity.setStatus("0");
        // 原有逻辑：插入活动
        int insert = this.activityDao.insert(activity);
        if (insert <= 0) return Result.error("新增活动失败");
        // 新增：关联图片
        if (activity.getPictureIds() != null && !activity.getPictureIds().isEmpty()) {
            Result<Boolean> bindResult = activityPictureService.bindPictureToActivity(activity.getActivityId(), activity.getPictureIds());
            if (!bindResult.isSuccess()) {
                throw new RuntimeException("活动图片关联失败：" + bindResult.getMsg());
            }
        }
        return Result.success(insert);
    }

    // 原有方法：showAllActivity（保持不变）
    @Override
    public Result<IPage<Activity>> showAllActivity(Integer pageNum, Integer pageSize,Integer outUserId) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Activity::getDelflag,"0");
        if(outUserId!=null){
                lambdaQueryWrapper.eq(Activity::getStatus,1);
        }
        Page<Activity> page1 = this.activityDao.selectPage(page, lambdaQueryWrapper);

        List<Integer> activityIdList = this.activityDao.selectActivities(outUserId);
        List<Integer> likes = this.activityDao.selectLikes(outUserId);

        List<Activity> activityList = page1.getRecords();
        if (!activityList.isEmpty()) {
            for (Activity activity : activityList) {
                // 新增：判断是否已报名
                activity.setIsLike(likes.contains(activity.getActivityId()) ? 1 : 0);
                activity.setIsJoin(activityIdList.contains(activity.getActivityId()) ? 1 : 0);
                Result<List<String>> imgUrlsResult = activityPictureService.getImgUrlsByActivityId(activity.getActivityId());
                Integer playeramount = activityDao.selectAmount(activity.getActivityId());
                activity.setPlayeramount(playeramount);
                if (imgUrlsResult.isSuccess()) {
                    activity.setImgUrls(imgUrlsResult.getData());
                } else {
                    activity.setImgUrls(new ArrayList<>()); // 避免null，返回空列表
                }
            }
        }

        return Result.success(page1);
    }

    // 原有方法：updateActivity（保持不变）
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

    // 改造：查询活动+返回图片URL
    @Override
    public Result<Activity> selectOneActivity(Integer id, Integer outUserId) {
        Activity activity = this.activityDao.selectOneActivity(id);
        List<Integer> list = this.activityDao.selectActivities(outUserId);
        List<Integer> likes = this.activityDao.selectLikes(outUserId);
        // 新增：查询图片URL并设置
        Result<List<String>> imgUrlsResult = activityPictureService.getImgUrlsByActivityId(id);
        if (imgUrlsResult.isSuccess()) {
            activity.setImgUrls(imgUrlsResult.getData());
            activity.setIsJoin(list.contains(activity.getActivityId()) ? 1 : 0);
            Integer playeramount = activityDao.selectAmount(activity.getActivityId());
            activity.setPlayeramount(playeramount);

            activity.setIsLike(likes.contains(activity.getActivityId()) ? 1 : 0);
        }
        return Result.success(activity);
    }

    @Override
    public Result<IPage<Activity>> showMyActivity(Integer pageNum, Integer pageSize, Integer outUserId) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<Integer> list = this.activityDao.selectActivities(outUserId);

        lambdaQueryWrapper.eq(Activity::getDelflag,"0")
                .eq(Activity::getStatus,1)
                .in(CollectionUtils.isNotEmpty(list), Activity::getActivityId, list);
        Page<Activity> page1 = this.activityDao.selectPage(page, lambdaQueryWrapper);

        List<Integer> activityIdList = this.activityDao.selectActivities(outUserId);
        List<Integer> likes = this.activityDao.selectLikes(outUserId);

        List<Activity> activityList = page1.getRecords();
        if (!activityList.isEmpty()) {
            for (Activity activity : activityList) {
                // 新增：判断是否已报名
                activity.setIsJoin(activityIdList.contains(activity.getActivityId()) ? 1 : 0);
                activity.setIsLike(likes.contains(activity.getActivityId()) ? 1 : 0);
                Result<List<String>> imgUrlsResult = activityPictureService.getImgUrlsByActivityId(activity.getActivityId());
                Integer playeramount = activityDao.selectAmount(activity.getActivityId());
                activity.setPlayeramount(playeramount);
                if (imgUrlsResult.isSuccess()) {
                    activity.setImgUrls(imgUrlsResult.getData());
                } else {
                    activity.setImgUrls(new ArrayList<>()); // 避免null，返回空列表
                }
            }
        }

        return Result.success(page1);
    }

    @Override
    public Result<IPage<Activity>> showMyCreatedActivity(Integer pageNum, Integer pageSize, Integer outUserId) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<Integer> list = this.activityDao.selectActivities(outUserId);
        lambdaQueryWrapper.eq(Activity::getDelflag,"0")
                .eq(Activity::getStatus,1)
                .in(CollectionUtils.isNotEmpty(list), Activity::getActivityId, list)
                .eq(Activity::getOutUserId,outUserId);
        Page<Activity> page1 = this.activityDao.selectPage(page, lambdaQueryWrapper);

        List<Integer> activityIdList = this.activityDao.selectLikes(outUserId);

        List<Activity> activityList = page1.getRecords();
        if (!activityList.isEmpty()) {
            for (Activity activity : activityList) {
                // 新增：判断是否已报名
                activity.setIsLike(activityIdList.contains(activity.getActivityId()) ? 1 : 0);
                activity.setIsJoin(list.contains(activity.getActivityId()) ? 1 : 0);
                Result<List<String>> imgUrlsResult = activityPictureService.getImgUrlsByActivityId(activity.getActivityId());
                Integer playeramount = activityDao.selectAmount(activity.getActivityId());
                activity.setPlayeramount(playeramount);
                if (imgUrlsResult.isSuccess()) {
                    activity.setImgUrls(imgUrlsResult.getData());
                } else {
                    activity.setImgUrls(new ArrayList<>()); // 避免null，返回空列表
                }
            }
        }

        return Result.success(page1);
    }
}