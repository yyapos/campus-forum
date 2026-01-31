package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.ActivityComment;
import com.shenkong.entity.Comment;
import com.shenkong.entity.Post;
import com.shenkong.service.ActivityCommentService;
import com.shenkong.service.CommentService;
import com.shenkong.service.PostService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:37
 * @Version: 1.0
 */
@RestController
@RequestMapping("/activityComment")
public class ActivityCommentController {

    @Autowired
    private ActivityCommentService activityCommentService;

    @RequestMapping("/addComment")
    public Result<Integer> addComment(@RequestBody ActivityComment activityComment){
        return this.activityCommentService.addComment(activityComment);
    }

}
