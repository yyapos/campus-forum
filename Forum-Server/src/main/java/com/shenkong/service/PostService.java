package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Post;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:49
 * @Version: 1.0
 */
@Service
public interface PostService {
    Result<IPage<Post>>  showAllPost(Integer pageNum, Integer pageSize, String postTitle, LocalDateTime publishTime, Integer id);

    Result<IPage<Post>> showHotPost(Integer pageNum, Integer pageSize,Integer id);

    Result<Integer> deletePost(Integer id);

    Post getById(Integer id,Integer outuserId);

    Result<Integer> addPost(Post post);

    Integer likePost(Integer id,Integer userId);

    Integer unlikePost(Integer id,Integer userId);

    Integer sharePost(Integer id);

    Integer unsharePost(Integer id);

    Result<Integer> updatePost(Post post);
}
