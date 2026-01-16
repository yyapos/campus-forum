package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Post;
import com.shenkong.service.PostService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:48
 * @Version: 1.0
 */
@RestController
@RequestMapping("/post")
public class PostController {

    @Autowired
    private PostService postService;

    @RequestMapping("/showAllPost")
    public Result<IPage<Post>>  showAllPost(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String postTitle,
            @RequestParam(required = false)LocalDateTime publishTime,
            @RequestParam Integer id
            ){
        return  this.postService.showAllPost(pageNum, pageSize, postTitle, publishTime,id);
    }

    @RequestMapping("/showHotPost")
    public Result<IPage<Post>> showHotPost(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Integer id
    ){
        return  this.postService.showHotPost(pageNum, pageSize,id);
    }

    @RequestMapping("/deletePost")
    public Result<Integer> deletePost(@RequestParam Integer id){
        return this.postService.deletePost(id);
    }


    @RequestMapping("/addPost")
    public Result<Integer> addPost(@RequestBody Post post){
        Result<Integer> result = this.postService.addPost(post);
        return result;
    }

    @RequestMapping("/likePost")
    public Result<Integer> likePost(@RequestParam Integer id,@RequestParam Integer userId){
        this.postService.likePost(id,userId);
        return null;
    }

    @RequestMapping("/unlikePost")
    public Result<Integer> unlikePost(@RequestParam Integer id,@RequestParam Integer userId){
        this.postService.unlikePost(id,userId);
        return null;
    }

    @RequestMapping("/sharePost")
    public Result<Integer> sharePost(@RequestParam Integer id){
        this.postService.sharePost(id);
        return null;
    }

    @RequestMapping("/unsharePost")
    public Result<Integer> unsharePost(@RequestParam Integer id){
        this.postService.unsharePost(id);
        return null;
    }

    @RequestMapping("/updatePost")
    public Result<Integer> updatePost(@RequestBody Post post){
        return  this.postService.updatePost(post);
    }
 }
