package com.shenkong.controller;

import com.shenkong.entity.Comment;
import com.shenkong.entity.Post;
import com.shenkong.service.CommentService;
import com.shenkong.service.PostService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;


    @GetMapping("/{postId}/detail")
    public Map<String, Object> getPostDetailWithComments(@PathVariable Integer postId) {
        Map<String, Object> result = new HashMap<>();
        Post post = postService.getById(postId);
        List<Comment> comments = commentService.getCommentsWithReplies(postId);
        result.put("post", post);
        result.put("comments", comments);
        return result;
    }
}
