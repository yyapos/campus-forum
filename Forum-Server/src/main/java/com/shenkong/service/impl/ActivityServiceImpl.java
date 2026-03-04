package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ActivityCommentDao;
import com.shenkong.dao.ActivityDao;
import com.shenkong.entity.Activity;
import com.shenkong.entity.ActivityComment;
import com.shenkong.service.ActivityPictureService;
import com.shenkong.service.ActivityService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ActivityServiceImpl implements ActivityService {
    @Autowired
    private ActivityDao activityDao;

    @Autowired
    private ActivityCommentDao activityCommentDao;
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
                lambdaQueryWrapper.eq(Activity::getStatus,2);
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


    // 新增：showAdminActivity（管理员查询所有活动）
    @Override
    public Result<Map<String, Object>> showAdminActivity(Integer pageNum, Integer pageSize) {
        HashMap<String, Object> map = new HashMap<>();

        // 1. 分页参数校验
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;
        IPage<Activity> page = new Page<>(pageNum, pageSize);

        // 2. 用QueryWrapper替代LambdaQueryWrapper
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("delflag", "0")
                // 核心：直接写原生排序SQL，QueryWrapper支持
                .orderByAsc("CASE WHEN status = '0' THEN 1 ELSE 2 END")
                .orderByDesc("createTime");

        // 3. 执行分页查询
        IPage<Activity> activityPage = activityDao.selectPage(page, queryWrapper);

        // 4. 封装结果
        map.put("activityList", activityPage.getRecords());
        map.put("total", activityPage.getTotal());
        map.put("current", activityPage.getCurrent());
        map.put("size", activityPage.getSize());
        return Result.success(map);
    }

    @Override
    public Activity getById(Integer activityId) {
        return this.activityDao.selectActivityById(activityId);
    }

    // 原有方法：updateActivity（保持不变）
    @Override
    public Result<Integer> updateActivity(Activity activity) {
        System.out.println(activity);
        LambdaUpdateWrapper<Activity> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(activity.getActivityTitle() != null,Activity::getActivityTitle,activity.getActivityTitle())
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
        // 1. 第一步：参数合法性校验（提前拦截无效参数）
        if (id == null || id < 1) {
            return Result.error("活动ID不能为空且必须为正整数");
        }
        if (outUserId == null || outUserId < 1) {
            return Result.error("用户ID不能为空且必须为正整数");
        }

        // 2. 查询活动主体，立即判空！
        Activity activity = this.activityDao.selectOneActivity(id);
        if (activity == null) {
            return Result.error("未找到ID为" + id + "的活动");
        }

        // 1. 先查询活动的一级评论（parentId = "0"），这里复用 ActivityCommentDao 的 selectFirstLevelCommentsByActivityId 方法
// 注：pageNum=0、pageSize=0 表示查询所有一级评论（若需要分页可传具体数值）
        List<ActivityComment> firstLevelComments = activityCommentDao.selectFirstLevelCommentsByActivityId(id, 0, 0);

// 2. 遍历一级评论，递归查询所有子回复（复用 ActivityCommentServiceImpl 里的 collectAllReplies 逻辑）
        for (ActivityComment firstComment : firstLevelComments) {
            List<ActivityComment> allReplies = new ArrayList<>();
            // 调用递归收集回复的方法（需把这个方法抽出来，或直接写在这里）
            collectAllReplies(firstComment.getCommentId().toString(), allReplies, activityCommentDao);
            // 给一级评论设置子回复列表
            firstComment.setChildren(allReplies);
        }

// 3. 给 Activity 实体设置评论列表（需给 Activity 实体新增 comments 字段）
        activity.setComments(firstLevelComments);

        // 3. 查询用户关联的活动、点赞列表（提前查，避免后续重复查）
        List<Integer> joinList = this.activityDao.selectActivities(outUserId);
        List<Integer> likeList = this.activityDao.selectLikes(outUserId);

        // 4. 查询活动图片URL
        Result<List<String>> imgUrlsResult = activityPictureService.getImgUrlsByActivityId(id);
        if (imgUrlsResult.isSuccess()) {
            // 此时activity非空，可安全调用setImgUrls
            activity.setImgUrls(imgUrlsResult.getData());
        } else {
            // 图片查询失败时，显式设为null，避免后续空指针
            activity.setImgUrls(null);
        }

        // 5. 设置是否参与（先判空activity.getActivityId()，双重保险）
        Integer activityId = activity.getActivityId();
        if (activityId != null) {
            activity.setIsJoin(joinList.contains(activityId) ? 1 : 0);
            // 查询参与人数
            Integer playerAmount = activityDao.selectAmount(activityId);
            activity.setPlayeramount(playerAmount == null ? 0 : playerAmount); // 人数为空设为0
            // 设置是否点赞
            activity.setIsLike(likeList.contains(activityId) ? 1 : 0);
        } else {
            // 极端情况：活动ID为空，默认设为未参与、未点赞
            activity.setIsJoin(0);
            activity.setPlayeramount(0);
            activity.setIsLike(0);
        }

        // 6. 返回最终结果（此时activity一定非空）
        return Result.success(activity);
    }

    @Override
    public Result<Object> showMyActivity(Integer pageNum, Integer pageSize, Integer outUserId) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<Integer> list = this.activityDao.selectActivities(outUserId);
        if (list.size()==0){
            return Result.success("您暂无活动");
        }

        lambdaQueryWrapper.eq(Activity::getDelflag,"0")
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
    public Result<Object> showMyCreatedActivity(Integer pageNum, Integer pageSize, Integer outUserId) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<Integer> list = this.activityDao.selectActivities(outUserId);
        lambdaQueryWrapper.eq(Activity::getDelflag,"0")
                .eq(Activity::getStatus,"2")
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

    /**
     * 递归收集指定父评论的所有子回复
     * @param parentId 父评论ID
     * @param allReplies 存储所有回复的列表
     * @param activityCommentDao DAO层对象（需注入）
     */
    private void collectAllReplies(String parentId, List<ActivityComment> allReplies, ActivityCommentDao activityCommentDao) {
        Queue<String> parentIdQueue = new LinkedList<>();
        parentIdQueue.add(parentId);

        while (!parentIdQueue.isEmpty()) {
            String currentParentId = parentIdQueue.poll();
            // 调用 ActivityCommentDao 的 selectRepliesByParentId 方法查询直接回复
            List<ActivityComment> directReplies = activityCommentDao.selectRepliesByParentId(currentParentId);
            if (CollectionUtils.isEmpty(directReplies)) {
                continue;
            }
            allReplies.addAll(directReplies);
            // 把当前回复的ID加入队列，继续查询它的子回复
            directReplies.forEach(reply -> parentIdQueue.add(reply.getCommentId().toString()));
        }
    }
}