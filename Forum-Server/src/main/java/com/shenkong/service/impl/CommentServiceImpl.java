package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.CommentDao;
import com.shenkong.entity.Comment;
import com.shenkong.entity.Post;
import com.shenkong.service.CommentService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:40
 * @Version: 1.0
 */
@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentDao commentDao;
    @Override
    public List<Comment> getCommentsWithReplies(Integer postId, Integer userId,Integer pageNum,Integer pageSize) {

        if (pageNum>0){
            pageNum = (pageNum-1) * pageSize;
        }
        if (postId == null || postId <= 0 || userId == null || userId <= 0) {
            return Collections.emptyList();
        }

        List<Comment> firstLevelComments = commentDao.selectFirstLevelCommentsByPostId(postId,pageNum,pageSize);
        if (CollectionUtils.isEmpty(firstLevelComments)) {
            return Collections.emptyList();
        }

        List<Integer> userLikeCommentIds = commentDao.getLike(userId);
        Set<Integer> userLikeCommentIdSet = new HashSet<>(userLikeCommentIds);

        Set<Integer> allUserIds = new HashSet<>();
        firstLevelComments.forEach(comment -> allUserIds.add(comment.getUserId()));

        for (Comment firstLevelComment : firstLevelComments) {
            List<Comment> allReplies = new ArrayList<>();
            collectAllReplies(firstLevelComment.getCommentId(), allReplies);

            allReplies.forEach(reply -> allUserIds.add(reply.getUserId()));

            Map<Integer, String> userNameMap = batchGetUserName(allUserIds);
            Map<Integer, String> userAvatarMap = batchGetUserAvatar(allUserIds);

            fillCommentUserInfo(firstLevelComment, userNameMap, userAvatarMap);
            fillCommentLikeStatus(firstLevelComment, userLikeCommentIdSet, userId);

            List<Comment> processedReplies = allReplies.stream()
                    .peek(reply -> {
                        fillCommentUserInfo(reply, userNameMap, userAvatarMap);
                        fillCommentLikeStatus(reply, userLikeCommentIdSet, userId);
                        reply.setReplyList(null);
                    })
                    .collect(Collectors.toList());

            firstLevelComment.setReplyList(processedReplies);
        }

        return firstLevelComments;
    }
    private void collectAllReplies(Integer parentId, List<Comment> allReplies) {
        Queue<Integer> parentIdQueue = new LinkedList<>();
        parentIdQueue.add(parentId);

        while (!parentIdQueue.isEmpty()) {
            Integer currentParentId = parentIdQueue.poll();
            List<Comment> directReplies = commentDao.selectRepliesByParentId(currentParentId);
            if (CollectionUtils.isEmpty(directReplies)) {
                continue;
            }
            allReplies.addAll(directReplies);
            directReplies.forEach(reply -> parentIdQueue.add(reply.getCommentId()));
        }
    }

    private Map<Integer, String> batchGetUserName(Collection<Integer> userIds) {
        Map<Integer, String> userNameMap = new HashMap<>();
        userIds.forEach(userId -> {
            String userName = commentDao.selectUserName(userId);
            userNameMap.put(userId, userName);
        });
        return userNameMap;
    }

    private Map<Integer, String> batchGetUserAvatar(Collection<Integer> userIds) {
        Map<Integer, String> userAvatarMap = new HashMap<>();
        userIds.forEach(userId -> {
            String avatar = commentDao.selectUserAvatar(userId);
            userAvatarMap.put(userId, avatar);
        });
        return userAvatarMap;
    }

    private void fillCommentUserInfo(Comment comment, Map<Integer, String> userNameMap, Map<Integer, String> userAvatarMap) {
        comment.setUserName(userNameMap.get(comment.getUserId()));
        comment.setAvatar(userAvatarMap.get(comment.getUserId()));
    }
    private void fillCommentLikeStatus(Comment comment, Set<Integer> userLikeCommentIdSet, Integer userId) {
        // 原逻辑的错误条件（reply.getUserId().equals(userId)）已移除
        comment.setIsLike(userLikeCommentIdSet.contains(comment.getCommentId()) ? 1 : 0);
    }

    @Override
    public Result<Integer> addComment(Comment comment) {
        int insert = this.commentDao.insert(comment);
        return Result.success(insert);
    }

    @Override
    public String selectUserName(Integer userId) {
        String s = this.commentDao.selectUserName(userId);
        return s;
    }

    @Override
    public void addCommentAmount(Integer postId) {
        this.commentDao.addCommentAmount(postId);

    }

    @Override
    public void likeComment(Integer id,Integer userId) {
        this.commentDao.likeComment(id);
        this.commentDao.addLikeComment(id,userId);
    }

    @Override
    public void unlikeComment(Integer id,Integer userId) {
        this.commentDao.unlikeComment(id);
        this.commentDao.deleteLikeComment(id,userId);
    }

    @Override
    public Result<Map<String,Object>> listsMain(Integer id, Integer userId, Integer pageNum, Integer pageSize) {
        Integer total = this.commentDao.getTotal();
        List<Comment> lists = this.commentDao.getList(id,userId,pageNum,pageSize);
        System.out.println(lists);
        List<Integer> comms = this.commentDao.getLike(userId);
        for (Comment list : lists) {
            if (list.getUserId().equals(userId)&&comms.contains(list.getCommentId())){
                list.setIsLike(1);
            }
            else{
                list.setIsLike(0);
            }
           // loadRepliesRecursively(list,userId,comms);
            String s = this.commentDao.selectUserName(list.getUserId());
            String avator = this.commentDao.selectUserAvatar(list.getUserId());
            list.setUserName(s);
            list.setAvatar(avator);
        }
        HashMap<String,Object> map = new HashMap<>();
        map.put("total",total);
        map.put("data",lists);
        return Result.success(map);
    }

    @Override
    public String selectCommentName(Integer parentId) {
        String s = this.commentDao.selectCommentName(parentId);
        return s;
    }

    @Override
    public Integer selectCommentId(Integer parentId) {
        Integer integer = this.commentDao.selectCommentId(parentId);
        return integer;
    }

    @Override
    public Integer getTotal(Integer postId) {
        Integer total1 = this.commentDao.getTotal1(postId);
        return total1;
    }

    @Override
    public Result<IPage<Comment>> showMyComment(Integer pageNum, Integer pageSize, Integer userId) {
        IPage<Comment> page = new Page<>(pageNum, pageSize);
        IPage<Comment> commentIPage = this.commentDao.selectPage(page, new LambdaQueryWrapper<Comment>().eq(Comment::getUserId, userId));
        List<Comment> records = commentIPage.getRecords();
        List<Integer> comm = this.commentDao.getLike(userId);
        for (Comment record : records) {
            record.setIsLike(comm.contains(record.getCommentId())?1:0);
            Integer postId = record.getPostId();
            Post post = this.commentDao.selectPostById(postId);
            record.setPosttitle(post.getPostTitle());


        }
        return Result.success(commentIPage);
    }


//    private void loadRepliesRecursively(Comment comment,Integer userId,List<Integer> comm) {
//
//        List<Comment> replies = commentDao.selectRepliesByParentId(comment.getCommentId());
//        if (!replies.isEmpty()) {
//            comment.setReplyList(replies);
//
//            for (Comment reply : replies) {
//                loadRepliesRecursively(reply,userId,comm);
//                if (reply.getUserId().equals(userId)&&comm.contains(reply.getCommentId())){
//                    reply.setIsLike(1);
//                }
//                else{
//                    reply.setIsLike(0);
//                }
//                String s = this.commentDao.selectUserName(comment.getUserId());
//                String avator = this.commentDao.selectUserAvatar(comment.getUserId());
//                reply.setUserName(s);
//                reply.setAvatar(avator);
//            }
//        }
//    }
}
