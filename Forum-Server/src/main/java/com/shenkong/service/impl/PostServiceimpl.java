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
import java.util.Collection;
import java.util.List;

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
    public Result<IPage<Post>> showAllPost(Integer pageNum, Integer pageSize, String postTitle, LocalDateTime publishTime) {
        Page<Post> page = new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<Post> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Post::getDelflag,"0");
        if(StringUtils.hasText(postTitle)){
            lambdaQueryWrapper.like(Post::getPostTitle,postTitle);
        }
        if(publishTime!=null&&!publishTime.equals("")) {
            lambdaQueryWrapper.eq(Post::getPublishTime,publishTime);
        }
        lambdaQueryWrapper.orderByDesc(Post::getPublishTime);
        Page<Post> postPage = this.postDao.selectPage(page, lambdaQueryWrapper);

        List<Post> postList = postPage.getRecords();
        if(CollectionUtils.isNotEmpty(postList)){
            postList.forEach(post -> {
                Integer userId = post.getUserId();
                Integer schoolId = this.postDao.getSchoolIdByOutUserId(userId);
                if(userId!=null){
                    String userName = this.postDao.selectUserNameByUserId(userId);
                    String avatar = this.postDao.selectUserAvatarByUserId(userId);
                    String schoolName = this.postDao.selectUserSchoolByUserId(schoolId);
                    post.setUserName(userName);
                    post.setSchoolName(schoolName);
                    post.setAvatar(avatar);
                }
            });
        }
        return Result.success(postPage);
    }

    @Override
    public Result<IPage<Post>> showHotPost(Integer pageNum, Integer pageSize) {
        Page<Post> page = new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<Post> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Post::getDelflag,"0");
        lambdaQueryWrapper.orderByAsc(Post::getLikeNum);
        Page<Post> postPage = this.postDao.selectPage(page, lambdaQueryWrapper);

        List<Post> postList = postPage.getRecords();
        if(CollectionUtils.isNotEmpty(postList)){
            postList.forEach(post -> {
                Integer userId = post.getUserId();
                Integer schoolId = this.postDao.getSchoolIdByOutUserId(userId);
                if(userId!=null){
                    String userName = this.postDao.selectUserNameByUserId(userId);
                    String avatar = this.postDao.selectUserAvatarByUserId(userId);
                    String schoolName = this.postDao.selectUserSchoolByUserId(schoolId);
                    post.setUserName(userName);
                    post.setSchoolName(schoolName);
                    post.setAvatar(avatar);
                }
            });
        }
        return Result.success(postPage);
    }



    @Override
    public Result<Integer> deletePost(Integer id) {
        LambdaUpdateWrapper<Post> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Post::getDelflag,"1")
                .eq(Post::getPostId,id);
        int update = this.postDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Post getById(Integer id) {
        Post post = this.postDao.selectById(id);
        Integer userId = post.getUserId();
        Integer schoolId = this.postDao.getSchoolIdByOutUserId(userId);
        if(userId!=null){
            String userName = this.postDao.selectUserNameByUserId(userId);
            String avatar = this.postDao.selectUserAvatarByUserId(userId);
            String schoolName = this.postDao.selectUserSchoolByUserId(schoolId);
            post.setUserName(userName);
            post.setSchoolName(schoolName);
            post.setAvatar(avatar);
        }

        return post;
    }

    @Override
    public Result<Integer> addPost(Post post) {
        int insert = this.postDao.insert(post);
        return Result.success(insert);
    }

    @Override
    public Integer likePost(Integer id) {
        this.postDao.likePost(id);
        return null;
    }

    @Override
    public Integer unlikePost(Integer id) {
        this.postDao.unlikePost(id);
        return null;
    }

    @Override
    public Integer sharePost(Integer id) {
        this.postDao.sharePost(id);
        return null;
    }

    @Override
    public Integer unsharePost(Integer id) {
        this.postDao.unsharePost(id);
        return null;
    }

    @Override
    public Result<Integer> updatePost(Post post) {
        LambdaUpdateWrapper<Post> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(post.getStatus()),Post::getStatus,post.getStatus())
                    .set(StringUtils.hasText(post.getDelflag()),Post::getDelflag,post.getDelflag())
                    .eq(Post::getPostId,post.getPostId());
        int update = this.postDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

}
