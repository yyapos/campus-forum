package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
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
    public Map<String, Object> getPostDetailWithComments(@PathVariable Integer postId,
                                                         @RequestParam Integer userId,
                                                         @RequestParam(defaultValue = "0") Integer pageNum,
                                                         @RequestParam(defaultValue = "10") Integer pageSize
                                                         ) {
        Map<String, Object> result = new HashMap<>();
        Post post = postService.getById(postId,userId);
        String s = this.commentService.selectUserName(post.getUserId());
        post.setUserName(s);
        List<Comment> comments = commentService.getCommentsWithReplies(postId,userId,pageNum,pageSize);
        Integer total = this.commentService.getTotal(postId);
        result.put("total",total);
        result.put("current",pageNum+1);
        result.put("page",pageSize);

        System.out.println(comments);
        for (Comment comment : comments) {
            if (comment.getParentId()==0){
                String s1 = this.commentService.selectUserName(comment.getPostId());
                comment.setTocommentName(s1);
                List<Comment> replyList = comment.getReplyList();
                for (Comment comment1 : replyList) {
                    Integer id1 = this.commentService.selectCommentId(comment1.getParentId());
                    String s2 = this.commentService.selectUserName(id1);
                    comment1.setTocommentName(s2);
                }
            }

        }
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

    @RequestMapping("/showMyComment")
    public Result<IPage<Comment>> showMyComment(@RequestParam Integer pageNum,
                                                @RequestParam Integer pageSize,
                                                @RequestParam Integer userId){
        return this.commentService.showMyComment(pageNum,pageSize,userId);
    }
}
