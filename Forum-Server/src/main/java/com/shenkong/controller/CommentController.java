package com.shenkong.controller;

import com.shenkong.entity.Comment;
import com.shenkong.entity.Post;
import com.shenkong.service.CommentService;
import com.shenkong.service.PostService;
import com.shenkong.util.Result;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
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
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private PostService postService;

    @Autowired
    private CommentService commentService;



    @GetMapping("/{postId}/detail")
    public Map<String, Object> getPostDetailWithComments(@PathVariable Integer postId,@RequestParam Integer userId) {
        Map<String, Object> result = new HashMap<>();
        Post post = postService.getById(postId,userId);
        String s = this.commentService.selectUserName(post.getUserId());
        post.setUserName(s);
        List<Comment> comments = commentService.getCommentsWithReplies(postId,userId);
        result.put("post", post);
        result.put("comments", comments);


        return result;
    }


    @RequestMapping("/addComment")
    public Result<Integer> addComment(@RequestBody Comment comment){
        this.commentService.addCommentAmount(comment.getPostId());
        return this.commentService.addComment(comment);
    }

    @RequestMapping("/likeComment")
    public Integer likeComment(@RequestParam Integer id,@RequestParam Integer userId){
        this.commentService.likeComment(id,userId);
        return 1;
    }

    @RequestMapping("/unlikeComment")
    public Integer unlikeComment(@RequestParam Integer id,@RequestParam Integer userId){
        this.commentService.unlikeComment(id,userId);
        return 1;
    }

    @RequestMapping("/listsMain")
    public Result<Map<String,Object>> listsMain(@RequestParam Integer id,
                                   @RequestParam Integer userId,
                                   @RequestParam(defaultValue = "0") Integer  pageNum,
                                   @RequestParam(defaultValue = "10") Integer pageSize
                                   ){
        Result<Map<String, Object>> mapResult = this.commentService.listsMain(id, userId, pageNum, pageSize);
        return mapResult;
    }
}
