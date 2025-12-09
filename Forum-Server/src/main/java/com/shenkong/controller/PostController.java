package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Post;
import com.shenkong.service.PostService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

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
    public Result<IPage<Post>> showAllPost(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String postTitle,
            @RequestParam(required = false)LocalDateTime publishTime
            ){
        return  this.postService.showAllPost(pageNum, pageSize, postTitle, publishTime);
    }

    @RequestMapping("/deletePost")
    public Result<Integer> deletePost(@RequestParam Integer id){
        return this.postService.deletePost(id);
    }
 }
