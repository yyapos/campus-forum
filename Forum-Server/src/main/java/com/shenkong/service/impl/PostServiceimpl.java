package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.PostDao;
import com.shenkong.entity.Post;
import com.shenkong.service.PostService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:49
 * @Version: 1.0
 */
@Service
public class PostServiceimpl implements PostService {

    @Autowired
    private PostDao postDao;

    @Override
    public Result<IPage<Post>> showAllPost(Integer pageNum, Integer pageSize, String postTitle, LocalDateTime publishTime, Integer id) {
        Page<Post> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Post> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Post::getDelflag, "0");
        if (StringUtils.hasText(postTitle)) {
            lambdaQueryWrapper.like(Post::getPostTitle, postTitle);
        }
        if (publishTime != null) {
            lambdaQueryWrapper.eq(Post::getPublishTime, publishTime);
        }

        lambdaQueryWrapper.orderByDesc(Post::getPublishTime);

        Page<Post> postPage = this.postDao.selectPage(page, lambdaQueryWrapper);
        List<Post> postList = postPage.getRecords();

        if (CollectionUtils.isNotEmpty(postList)) {
            // 1. 收集所有用户ID，批量查询用户信息（避免逐个查询）
            Set<Integer> userIds = postList.stream()
                    .map(Post::getUserId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            Map<Integer, String> userNameMap = new HashMap<>();
            Map<Integer, String> userAvatarMap = new HashMap<>();
            Map<Integer, Integer> userSchoolIdMap = new HashMap<>();
            for (Integer userId : userIds) {
                userNameMap.put(userId, postDao.selectUserNameByUserId(userId));
                userAvatarMap.put(userId, postDao.selectUserAvatarByUserId(userId));
                userSchoolIdMap.put(userId, postDao.getSchoolIdByOutUserId(userId));
            }
            Set<Integer> schoolIds = userSchoolIdMap.values().stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<Integer, String> schoolNameMap = new HashMap<>();
            for (Integer schoolId : schoolIds) {
                schoolNameMap.put(schoolId, postDao.selectUserSchoolByUserId(schoolId));
            }
            List<Integer> likedPostIds = new ArrayList<>();
            if (id != null) {
                likedPostIds = postDao.getIsLike(id);
                likedPostIds = likedPostIds == null ? Collections.emptyList() : likedPostIds;
            }

            List<Integer> finalLikedPostIds = likedPostIds;
            postList.forEach(post -> {
                Integer userId = post.getUserId();
                if (userId != null) {
                    post.setUserName(userNameMap.get(userId));
                    post.setAvatar(userAvatarMap.get(userId));
                    Integer schoolId = userSchoolIdMap.get(userId);
                    post.setSchoolName(schoolId != null ? schoolNameMap.get(schoolId) : null);
                    Integer postId = post.getPostId();
                    if (postId != null) {
                        post.setIsLike(finalLikedPostIds.contains(postId) ? 1 : 0);
                    } else {
                        post.setIsLike(0);
                    }
                }
            });
        }

        return Result.success(postPage);
    }

    @Override
    public Result<IPage<Post>> showHotPost(Integer pageNum, Integer pageSize,Integer id) {
        Page<Post> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Post> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Post::getDelflag, "0");

        lambdaQueryWrapper.orderByDesc(Post::getLikeNum);

        Page<Post> postPage = this.postDao.selectPage(page, lambdaQueryWrapper);
        List<Post> postList = postPage.getRecords();

        if (CollectionUtils.isNotEmpty(postList)) {
            Set<Integer> userIds = postList.stream()
                    .map(Post::getUserId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            Map<Integer, String> userNameMap = new HashMap<>();
            Map<Integer, String> userAvatarMap = new HashMap<>();
            Map<Integer, Integer> userSchoolIdMap = new HashMap<>();
            for (Integer userId : userIds) {
                userNameMap.put(userId, postDao.selectUserNameByUserId(userId));
                userAvatarMap.put(userId, postDao.selectUserAvatarByUserId(userId));
                userSchoolIdMap.put(userId, postDao.getSchoolIdByOutUserId(userId));
            }
            Set<Integer> schoolIds = userSchoolIdMap.values().stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<Integer, String> schoolNameMap = new HashMap<>();
            for (Integer schoolId : schoolIds) {
                schoolNameMap.put(schoolId, postDao.selectUserSchoolByUserId(schoolId));
            }
            List<Integer> likedPostIds = new ArrayList<>();
            if (id != null) {
                likedPostIds = postDao.getIsLike(id);
                likedPostIds = likedPostIds == null ? Collections.emptyList() : likedPostIds;
            }

            List<Integer> finalLikedPostIds = likedPostIds;
            postList.forEach(post -> {
                Integer userId = post.getUserId();
                if (userId != null) {
                    post.setUserName(userNameMap.get(userId));
                    post.setAvatar(userAvatarMap.get(userId));
                    Integer schoolId = userSchoolIdMap.get(userId);
                    post.setSchoolName(schoolId != null ? schoolNameMap.get(schoolId) : null);
                    Integer postId = post.getPostId();
                    if (postId != null) {
                        post.setIsLike(finalLikedPostIds.contains(postId) ? 1 : 0);
                    } else {
                        post.setIsLike(0);
                    }
                }
            });
        }

        return Result.success(postPage);
    }

    @Override
    public Result<Integer> deletePost(Integer id) {
        LambdaUpdateWrapper<Post> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Post::getDelflag, "1")
                .eq(Post::getPostId, id);
        int update = this.postDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Post getById(Integer id,Integer outuserId) {
        Post post = this.postDao.selectById(id);
        List<Integer> lists = this.postDao.getLike(id);
        if (post == null) {
            return null;
        }

        Integer userId = post.getUserId();
        if (userId != null) {
            if (lists.contains(outuserId)){
                System.out.println("设置");
                post.setIsLike(1);
            }
            else{
                post.setIsLike(0);
            }

            Integer schoolId = postDao.getSchoolIdByOutUserId(userId);
            post.setUserName(postDao.selectUserNameByUserId(userId));
            post.setAvatar(postDao.selectUserAvatarByUserId(userId));
            post.setSchoolName(schoolId != null ? postDao.selectUserSchoolByUserId(schoolId) : null);
        }

        return post;
    }

    @Override
    public Result<Integer> addPost(Post post) {
        int insert = this.postDao.insert(post);
        return Result.success(insert);
    }

    @Override
    public Integer likePost(Integer id, Integer userId) {
        // 防御：参数非空判断
        if (id == null || userId == null) {
            return 0;
        }
        postDao.likePost(id);
        postDao.addLikeMessage(id, userId);
        return 1; // 改为返回 1 表示成功，更有意义
    }

    @Override
    public Integer unlikePost(Integer id, Integer userId) {
        if (id == null || userId == null) {
            return 0;
        }
        postDao.unlikePost(id);
        postDao.addunLikeMessage(id, userId);
        return 1;
    }

    @Override
    public Integer sharePost(Integer id) {
        if (id == null) {
            return 0;
        }
        postDao.sharePost(id);
        return 1;
    }

    @Override
    public Integer unsharePost(Integer id) {
        if (id == null) {
            return 0;
        }
        postDao.unsharePost(id);
        return 1;
    }

    @Override
    public Result<Integer> updatePost(Post post) {
        if (post == null || post.getPostId() == null) {
            return Result.success(0); // 参数无效时返回 0
        }

        LambdaUpdateWrapper<Post> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(post.getStatus()), Post::getStatus, post.getStatus())
                .set(StringUtils.hasText(post.getDelflag()), Post::getDelflag, post.getDelflag())
                .eq(Post::getPostId, post.getPostId());

        int update = this.postDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

}
