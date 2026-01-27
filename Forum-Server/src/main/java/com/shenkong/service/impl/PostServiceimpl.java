package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.PostDao;
import com.shenkong.entity.Post;
import com.shenkong.service.PostPictureService;
import com.shenkong.service.PostService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 帖子服务实现类（保持原有风格，新增图片关联逻辑）
 */
@Service
public class PostServiceimpl implements PostService {

    @Autowired
    private PostDao postDao;

    // 注入图片服务
    @Autowired
    private PostPictureService postPictureService;

    // ========== 原有方法保持不变，仅修改addPost方法 ==========
    @Override
    public Result<IPage<Post>> showAllPost(Integer pageNum, Integer pageSize, String postTitle, LocalDateTime publishTime, Integer id) {
        // 原有逻辑不变，此处省略（保持你原来的代码）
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
    public Result<IPage<Post>> showHotPost(Integer pageNum, Integer pageSize, Integer id) {
        // 原有逻辑不变，此处省略（保持你原来的代码）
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
        // 原有逻辑不变
        LambdaUpdateWrapper<Post> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Post::getDelflag, "1")
                .eq(Post::getPostId, id);
        int update = this.postDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    @Override
    public Post getById(Integer id, Integer outuserId) {
        // 1. 查询帖子基础信息（原有逻辑）
        Post post = this.postDao.selectById(id);
        List<Integer> lists = this.postDao.getLike(id);
        if (post == null) {
            return null;
        }

        // ========== 新增：查询图片URL列表 ==========
        Result<List<String>> imgUrlsResult = postPictureService.getImgUrlsByPostId(id);
        if (imgUrlsResult.isSuccess()) {
            post.setImgUrls(imgUrlsResult.getData()); // 把图片URL设置到post对象中
        } else {
            post.setImgUrls(new ArrayList<>()); // 失败时设为空列表，避免null
        }

        // 2. 原有用户信息+点赞状态逻辑（保持不变）
        Integer userId = post.getUserId();
        if (userId != null) {
            if (lists.contains(outuserId)){
                System.out.println("设置");
                post.setIsLike(1);
            } else{
                post.setIsLike(0);
            }

            Integer schoolId = postDao.getSchoolIdByOutUserId(userId);
            post.setUserName(postDao.selectUserNameByUserId(userId));
            post.setAvatar(postDao.selectUserAvatarByUserId(userId));
            post.setSchoolName(schoolId != null ? postDao.selectUserSchoolByUserId(schoolId) : null);
        }

        return post;
    }

    /**
     * 新增帖子（改造后，支持关联图片）
     */
    @Override
    @Transactional // 加事务，保证帖子和图片关联的原子性
    public Result<Integer> addPost(Post post) {
        // 1. 参数校验
        if (post == null || !StringUtils.hasText(post.getPostTitle()) || !StringUtils.hasText(post.getPostContent()) || post.getUserId() == null) {
            return Result.error("帖子标题、内容、发布人ID不能为空");
        }

        // 2. 填充默认值
        post.setPublishTime(LocalDateTime.now());
        post.setDelflag("0"); // 未删除
        post.setLikeNum(0); // 初始点赞数
        post.setForwardNum(0); // 初始转发数
        post.setCollectNum(0); // 初始收藏数
        post.setStatus("0"); // 0=待审核

        // 3. 插入帖子主表
        int insert = this.postDao.insert(post);
        if (insert <= 0) {
            return Result.error("新增帖子失败");
        }

        // 4. 关联图片（如果有图片ID列表）
        if (post.getPictureIds() != null && !post.getPictureIds().isEmpty()) {
            Result<Boolean> bindResult = postPictureService.bindPictureToPost(post.getPostId(), post.getPictureIds());
            if (!bindResult.isSuccess()) {
                // 关联失败，抛出异常触发事务回滚
                throw new RuntimeException("关联图片失败：" + bindResult.getMsg());
            }
        }

        return Result.success(insert);
    }

    @Override
    public Integer likePost(Integer id, Integer userId) {
        // 原有逻辑不变
        if (id == null || userId == null) {
            return 0;
        }
        postDao.likePost(id);
        postDao.addLikeMessage(id, userId);
        return 1;
    }

    @Override
    public Integer unlikePost(Integer id, Integer userId) {
        // 原有逻辑不变
        if (id == null || userId == null) {
            return 0;
        }
        postDao.unlikePost(id);
        postDao.addunLikeMessage(id, userId);
        return 1;
    }

    @Override
    public Integer sharePost(Integer id) {
        // 原有逻辑不变
        if (id == null) {
            return 0;
        }
        postDao.sharePost(id);
        return 1;
    }

    @Override
    public Integer unsharePost(Integer id) {
        // 原有逻辑不变
        if (id == null) {
            return 0;
        }
        postDao.unsharePost(id);
        return 1;
    }

    @Override
    public Result<Integer> updatePost(Post post) {
        // 原有逻辑不变
        if (post == null || post.getPostId() == null) {
            return Result.success(0);
        }

        LambdaUpdateWrapper<Post> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(StringUtils.hasText(post.getStatus()), Post::getStatus, post.getStatus())
                .set(StringUtils.hasText(post.getDelflag()), Post::getDelflag, post.getDelflag())
                .eq(Post::getPostId, post.getPostId());

        int update = this.postDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }

    // ========== 新增：查询帖子详情（含图片URL） ==========
    public Result<Post> getPostById(Integer postId) {
        // 1. 查询帖子基础信息
        Post post = this.postDao.selectById(postId);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        // 2. 查询图片URL列表并设置
        Result<List<String>> imgUrlsResult = postPictureService.getImgUrlsByPostId(postId);
        if (imgUrlsResult.isSuccess()) {
            post.setImgUrls(imgUrlsResult.getData());
        }

        // 3. 补充原有用户信息（和getById方法逻辑一致）
        Integer userId = post.getUserId();
        if (userId != null) {
            post.setUserName(postDao.selectUserNameByUserId(userId));
            post.setAvatar(postDao.selectUserAvatarByUserId(userId));
            Integer schoolId = postDao.getSchoolIdByOutUserId(userId);
            post.setSchoolName(schoolId != null ? postDao.selectUserSchoolByUserId(schoolId) : null);
        }

        return Result.success(post);
    }

    @Override
    public Result<IPage<Post>> showMyPost(Integer pageNum, Integer pageSize, Integer id) {
        LambdaQueryWrapper<Post> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Post::getUserId, id)
                .orderByDesc(Post::getPublishTime)
                .eq(Post::getDelflag, "0");

        IPage<Post> postIPage = this.postDao.selectPage(new Page<>(pageNum, pageSize), lambdaQueryWrapper);
        List<Post> records = postIPage.getRecords();
        records.forEach(post -> {
            List<Integer> isLike = this.postDao.getIsLike(id);
            post.setIsLike(isLike.contains(post.getPostId())?1:0);
            post.setUserName(postDao.selectUserNameByUserId(post.getUserId()));
            post.setAvatar(postDao.selectUserAvatarByUserId(post.getUserId()));
            Integer schoolId = postDao.getSchoolIdByOutUserId(post.getUserId());
            post.setSchoolName(schoolId != null ? postDao.selectUserSchoolByUserId(schoolId) : null);
        });
        return Result.success(postIPage);
    }

    @Override
    public Result<Map<String, Integer>> showMany(Integer outUserId) {
        int postAmount = this.postDao.getPostAmount(outUserId);
        int activityAmount = this.postDao.getAccticityAmount(outUserId);
        int noticeAmount = this.postDao.getNoticeAmount();
        Map<String,Integer> map = new HashMap<>();
        map.put("postAmount",postAmount);
        map.put("activityAmount",activityAmount);
        map.put("noticeAmount",noticeAmount);
        return Result.success(map);
    }

    @Override
    public Result<Map<String, Integer>> getPostAndUserMessage(Integer schoolId) {
        Map<String,Integer> map = new HashMap<>();
        Integer postCountBySchoolId = this.postDao.getPostCountBySchoolId(schoolId);
        Integer userCountBySchoolId = this.postDao.getUserCountBySchoolId(schoolId);
        map.put("postCount",postCountBySchoolId);
        map.put("userCount",userCountBySchoolId);
        return Result.success(map);
    }
}