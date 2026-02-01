package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dao.ActivityDao;
import com.shenkong.entity.Activity;
import com.shenkong.entity.ActivityComment;
import com.shenkong.service.ActivityCommentService;
import com.shenkong.service.ActivityPictureService;
import com.shenkong.service.ActivityService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 活动评论 Controller（对齐 CommentController 逻辑）
 */
@RestController
@RequestMapping("/activityComment")
public class ActivityCommentController {

    @Autowired
    private ActivityPictureService activityPictureService;

    @Autowired
    private ActivityService activityService;

    @Autowired
    private ActivityDao activityDao;
    @Autowired
    private ActivityCommentService activityCommentService;

    // 1. 查询活动详情+评论（含回复）
    @GetMapping("/{activityId}/detail")
    public Map<String, Object> getActivityDetailWithComments(@PathVariable Integer activityId,
                                                             @RequestParam Integer userId,
                                                             @RequestParam(defaultValue = "0") Integer pageNum,
                                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        // 补充：需注入 ActivityService 查询活动基础信息
        Activity activity = activityService.getById(activityId);

        String userName = activityCommentService.selectUserName(activity.getOutUserId());
        activity.setUserName(userName);

        List<Integer> activityIdList = this.activityDao.selectActivities(userId);
        List<Integer> likes = this.activityDao.selectLikes(userId);

        List<ActivityComment> comments = activityCommentService.getActivityCommentsWithReplies(activityId, userId, pageNum, pageSize);
        // 补充：判断用户是否已点赞

        comments.forEach(comment -> {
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
        });

        Integer total = activityCommentService.getTotal(activityId);

        result.put("total", total);
        result.put("current", pageNum + 1);
        result.put("page", pageSize);
        result.put("activity", activity);
        result.put("comments", comments);
        return result;
    }

    // 2. 新增活动评论
    @PostMapping("/addComment")
    public Result<Integer> addComment(@RequestBody ActivityComment comment) {
        activityCommentService.addActivityCommentAmount(comment.getActivityId());
        return activityCommentService.addComment(comment);
    }

    // 3. 评论点赞
    @PostMapping("/likeComment")
    public Integer likeComment(@RequestParam Integer id, @RequestParam Integer userId) {
        activityCommentService.likeComment(id, userId);
        return 1;
    }

    // 4. 取消评论点赞
    @PostMapping("/unlikeComment")
    public Integer unlikeComment(@RequestParam Integer id, @RequestParam Integer userId) {
        activityCommentService.unlikeComment(id, userId);
        return 1;
    }

    // 5. 查询活动主评论列表
    @GetMapping("/listsMain")
    public Result<Map<String, Object>> listsMain(@RequestParam Integer activityId,
                                                 @RequestParam Integer userId,
                                                 @RequestParam(defaultValue = "0") Integer pageNum,
                                                 @RequestParam(defaultValue = "10") Integer pageSize) {
        return activityCommentService.listsMain(activityId, userId, pageNum, pageSize);
    }

    // 6. 查询我的活动评论
    @GetMapping("/showMyComment")
    public Result<IPage<ActivityComment>> showMyComment(@RequestParam Integer pageNum,
                                                        @RequestParam Integer pageSize,
                                                        @RequestParam Integer userId) {
        return activityCommentService.showMyComment(pageNum, pageSize, userId);
    }
}