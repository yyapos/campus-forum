package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Post;
import com.shenkong.util.Result;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface PostService {
    // 原有方法保持不变（showAllPost、showHotPost、deletePost等）
    Result<IPage<Post>> showAllPost(Integer pageNum, Integer pageSize, String postTitle, LocalDateTime publishTime, Integer id);
    Result<IPage<Post>> showHotPost(Integer pageNum, Integer pageSize, Integer id);
    Result<Integer> deletePost(Integer id);
    Post getById(Integer id, Integer outuserId);
    Result<Integer> addPost(Post post);
    Integer likePost(Integer id, Integer userId);
    Integer unlikePost(Integer id, Integer userId);
    Integer sharePost(Integer id);
    Integer unsharePost(Integer id);
    Result<Integer> updatePost(Post post);

    // ========== 新增：和实现类对应的接口方法 ==========
    Result<Post> getPostById(Integer postId);

    Result<IPage<Post>> showMyPost(Integer pageNum, Integer pageSize, Integer id);

    Result<Map<String, Integer>> showMany(Integer outUserId);

    Result<Map<String, Integer>> getPostAndUserMessage(Integer schoolId);
}