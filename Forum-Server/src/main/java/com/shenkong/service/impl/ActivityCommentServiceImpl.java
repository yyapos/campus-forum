package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ActivityCommentDao;
import com.shenkong.entity.Activity;
import com.shenkong.entity.ActivityComment;
import com.shenkong.service.ActivityCommentService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 活动评论 Service 实现类（对齐 CommentServiceImpl 逻辑）
 */
@Service
public class ActivityCommentServiceImpl implements ActivityCommentService {

    @Autowired
    private ActivityCommentDao activityCommentDao;

    @Override
    public List<ActivityComment> getActivityCommentsWithReplies(Integer activityId, Integer userId, Integer pageNum, Integer pageSize) {
        // 1. 分页参数转换（前端页码→数据库偏移量）
        if (pageNum > 0) {
            pageNum = (pageNum - 1) * pageSize;
        }
        // 2. 参数校验
        if (activityId == null || activityId <= 0 || userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        // 3. 查询一级评论
        List<ActivityComment> firstLevelComments = activityCommentDao.selectFirstLevelCommentsByActivityId(activityId, pageNum, pageSize);
        if (CollectionUtils.isEmpty(firstLevelComments)) {
            return Collections.emptyList();
        }
        // 4. 查询用户点赞的评论ID（用于标记isLike）
        List<Integer> userLikeCommentIds = activityCommentDao.getLike(userId);
        Set<Integer> userLikeCommentIdSet = new HashSet<>(userLikeCommentIds);
        // 5. 收集所有评论者ID（批量查询用户信息，减少DB交互）
        Set<Integer> allUserIds = new HashSet<>();
        firstLevelComments.forEach(comment -> allUserIds.add(comment.getUserId()));
        // 6. 遍历一级评论，收集所有回复
        for (ActivityComment firstLevelComment : firstLevelComments) {
            List<ActivityComment> allReplies = new ArrayList<>();
            collectAllReplies(firstLevelComment.getCommentId().toString(), allReplies);
            // 收集回复的用户ID
            allReplies.forEach(reply -> allUserIds.add(reply.getUserId()));
            // 7. 批量查询用户名/头像
            Map<Integer, String> userNameMap = batchGetUserName(allUserIds);
            Map<Integer, String> userAvatarMap = batchGetUserAvatar(allUserIds);
            // 8. 填充一级评论信息
            fillCommentUserInfo(firstLevelComment, userNameMap, userAvatarMap);
            fillCommentLikeStatus(firstLevelComment, userLikeCommentIdSet, userId);
            // 9. 填充回复信息
            List<ActivityComment> processedReplies = allReplies.stream()
                    .peek(reply -> {
                        fillCommentUserInfo(reply, userNameMap, userAvatarMap);
                        fillCommentLikeStatus(reply, userLikeCommentIdSet, userId);
                        reply.setChildren(null); // 清空嵌套，避免冗余
                    })
                    .collect(Collectors.toList());
            firstLevelComment.setChildren(processedReplies);
        }
        return firstLevelComments;
    }

    // 广度优先遍历收集所有回复（避免递归栈溢出）
    private void collectAllReplies(String parentId, List<ActivityComment> allReplies) {
        Queue<String> parentIdQueue = new LinkedList<>();
        parentIdQueue.add(parentId);
        while (!parentIdQueue.isEmpty()) {
            String currentParentId = parentIdQueue.poll();
            List<ActivityComment> directReplies = activityCommentDao.selectRepliesByParentId(currentParentId);
            if (CollectionUtils.isEmpty(directReplies)) {
                continue;
            }
            allReplies.addAll(directReplies);
            directReplies.forEach(reply -> parentIdQueue.add(reply.getCommentId().toString()));
        }
    }

    // 批量查询用户名
    private Map<Integer, String> batchGetUserName(Collection<Integer> userIds) {
        Map<Integer, String> userNameMap = new HashMap<>();
        userIds.forEach(userId -> {
            String userName = activityCommentDao.selectUserName(userId);
            userNameMap.put(userId, userName);
        });
        return userNameMap;
    }

    // 批量查询用户头像
    private Map<Integer, String> batchGetUserAvatar(Collection<Integer> userIds) {
        Map<Integer, String> userAvatarMap = new HashMap<>();
        userIds.forEach(userId -> {
            String avatar = activityCommentDao.selectUserAvatar(userId);
            userAvatarMap.put(userId, avatar);
        });
        return userAvatarMap;
    }

    // 填充评论者用户名/头像
    private void fillCommentUserInfo(ActivityComment comment, Map<Integer, String> userNameMap, Map<Integer, String> userAvatarMap) {
        // 注：需给 ActivityComment 新增 userName/avatar 扩展字段（对齐 Comment 实体）
        comment.setUserName(userNameMap.get(comment.getUserId()));
        comment.setAvatar(userAvatarMap.get(comment.getUserId()));
    }

    // 填充点赞状态（isLike：1=已点赞，0=未点赞）
    private void fillCommentLikeStatus(ActivityComment comment, Set<Integer> userLikeCommentIdSet, Integer userId) {
        // 注：需给 ActivityComment 新增 isLike 扩展字段
        comment.setIsLike(userLikeCommentIdSet.contains(comment.getCommentId()) ? 1 : 0);
    }

    @Override
    public Result<Integer> addComment(ActivityComment comment) {
        int insert = activityCommentDao.insert(comment);
        return Result.success(insert);
    }

    @Override
    public String selectUserName(Integer userId) {
        return activityCommentDao.selectUserName(userId);
    }

    @Override
    public void addActivityCommentAmount(Integer activityId) {
        activityCommentDao.addActivityCommentAmount(activityId);
    }

    @Override
    public void likeComment(Integer id, Integer userId) {
        activityCommentDao.likeComment(id);
        activityCommentDao.addLikeComment(id, userId);
    }

    @Override
    public void unlikeComment(Integer id, Integer userId) {
        activityCommentDao.unlikeComment(id);
        activityCommentDao.deleteLikeComment(id, userId);
    }

    @Override
    public Result<Map<String, Object>> listsMain(Integer activityId, Integer userId, Integer pageNum, Integer pageSize) {
        Integer total = activityCommentDao.getTotal();
        List<ActivityComment> lists = activityCommentDao.getList(activityId, userId, pageNum, pageSize);
        // 查询用户点赞的评论ID
        List<Integer> comms = activityCommentDao.getLike(userId);
        // 填充点赞状态、用户名、头像
        for (ActivityComment list : lists) {
            list.setIsLike((list.getUserId().equals(userId) && comms.contains(list.getCommentId())) ? 1 : 0);
            list.setUserName(activityCommentDao.selectUserName(list.getUserId()));
            list.setAvatar(activityCommentDao.selectUserAvatar(list.getUserId()));
        }
        HashMap<String, Object> map = new HashMap<>();
        map.put("total", total);
        map.put("data", lists);
        return Result.success(map);
    }

    @Override
    public String selectCommentName(String parentId) {
        Integer userId = activityCommentDao.selectCommentId(parentId);
        return activityCommentDao.selectUserName(userId);
    }

    @Override
    public Integer selectCommentId(String parentId) {
        return activityCommentDao.selectCommentId(parentId);
    }

    @Override
    public Integer getTotal(Integer activityId) {
        return activityCommentDao.getTotalByActivityId(activityId);
    }

    @Override
    public Result<IPage<ActivityComment>> showMyComment(Integer pageNum, Integer pageSize, Integer userId) {
        IPage<ActivityComment> page = new Page<>(pageNum, pageSize);
        // 查询当前用户的活动评论
        IPage<ActivityComment> commentIPage = activityCommentDao.selectPage(page,
                new LambdaQueryWrapper<ActivityComment>().eq(ActivityComment::getUserId, userId));
        List<ActivityComment> records = commentIPage.getRecords();
        // 填充点赞状态、活动标题
        List<Integer> comm = activityCommentDao.getLike(userId);
        for (ActivityComment record : records) {
            record.setIsLike(comm.contains(record.getCommentId()) ? 1 : 0);
            Integer activityId = record.getActivityId();
            Activity activity = activityCommentDao.selectActivityById(activityId);
            // 注：需给 ActivityComment 新增 activityTitle 扩展字段
            record.setActivityTitle(activity.getActivityTitle());
        }
        return Result.success(commentIPage);
    }
}