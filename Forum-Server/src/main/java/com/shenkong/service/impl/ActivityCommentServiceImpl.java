package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ActivityCommentDao;
import com.shenkong.dao.CommentDao;
import com.shenkong.entity.ActivityComment;
import com.shenkong.entity.Comment;
import com.shenkong.entity.Post;
import com.shenkong.service.ActivityCommentService;
import com.shenkong.service.CommentService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:40
 * @Version: 1.0
 */
@Service
public class ActivityCommentServiceImpl implements ActivityCommentService {

    @Autowired
    private ActivityCommentDao activityCommentDao;

    @Override
    public Result<Integer> addComment(ActivityComment activityComment) {
        return Result.success(activityCommentDao.insert(activityComment));
    }

    @Override
    public List<ActivityComment> commens(List<Integer> firstIds) {
        if (CollectionUtils.isEmpty(firstIds)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<ActivityComment> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ActivityComment::getParentId, firstIds);
        return activityCommentDao.selectList(queryWrapper);
    }

}
