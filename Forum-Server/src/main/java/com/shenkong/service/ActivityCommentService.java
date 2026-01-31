package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.ActivityComment;
import com.shenkong.entity.Comment;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:39
 * @Version: 1.0
 */
@Service
public interface ActivityCommentService {

    Result<Integer> addComment(ActivityComment activityComment);

    List<ActivityComment> commens(List<Integer> firstIds);
}
