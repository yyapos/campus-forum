package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Post;
import com.shenkong.service.PostService;
import com.shenkong.service.impl.PostServiceimpl;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 帖子控制器（保持原有风格，新增查询详情接口）
 */
@RestController
@RequestMapping("/post")
public class PostController {

    @Autowired
    private PostService postService;

    // 原有接口保持不变
    @RequestMapping("/showAllPost")
    public Result<IPage<Post>> showAllPost(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String postTitle,
            @RequestParam(required = false) LocalDateTime publishTime,
            @RequestParam Integer id) {
        return this.postService.showAllPost(pageNum, pageSize, postTitle, publishTime, id);
    }

    @RequestMapping("/showMyPost")
    public Result<IPage<Post>> showMyPost(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Integer id) {
        return this.postService.showMyPost(pageNum, pageSize, id);
    }

    @RequestMapping("/showHotPost")
    public Result<IPage<Post>> showHotPost(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Integer id) {
        return this.postService.showHotPost(pageNum, pageSize, id);
    }

    @RequestMapping("/deletePost")
    public Result<Integer> deletePost(@RequestParam Integer id) {
        return this.postService.deletePost(id);
    }

    // 建议改为@PostMapping，符合RESTful规范
    @PostMapping("/addPost")
    public Result<Integer> addPost(@RequestBody Post post) {
        return this.postService.addPost(post);
    }

    @RequestMapping("/likePost")
    public Result<Integer> likePost(@RequestParam Integer id, @RequestParam Integer userId) {
        return Result.success(this.postService.likePost(id, userId));
    }

    @RequestMapping("/unlikePost")
    public Result<Integer> unlikePost(@RequestParam Integer id, @RequestParam Integer userId) {
        return Result.success(this.postService.unlikePost(id, userId));
    }

    @RequestMapping("/sharePost")
    public Result<Integer> sharePost(@RequestParam Integer id) {
        return Result.success(this.postService.sharePost(id));
    }

    @RequestMapping("/unsharePost")
    public Result<Integer> unsharePost(@RequestParam Integer id) {
        return Result.success(this.postService.unsharePost(id));
    }

    @RequestMapping("/updatePost")
    public Result<Integer> updatePost(@RequestBody Post post) {
        return this.postService.updatePost(post);
    }

    // ========== 新增：查询帖子详情（含图片） ==========
    @GetMapping("/getPostById")
    public Result<Post> getPostById(@RequestParam Integer postId) {
        // 注意：这里需要确保PostService接口中新增了getPostById方法
        return ((PostServiceimpl) postService).getPostById(postId);
        // 更规范的方式：在PostService接口中添加getPostById方法，此处直接调用postService.getPostById(postId)
    }

    @RequestMapping("showMany")
    public Result<Map<String,Integer>> showMany(@RequestParam Integer outUserId){
        return this.postService.showMany(outUserId);
    }

    @RequestMapping("/getPostAndUserMessage")
    public Result<Map<String,Integer>> getPostAndUserMessage(@RequestParam Integer schoolId){
        return this.postService.getPostAndUserMessage(schoolId);
    }


}