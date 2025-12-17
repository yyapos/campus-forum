package com.shenkong.service.impl;

import com.shenkong.dao.CommentDao;
import com.shenkong.entity.Comment;
import com.shenkong.service.CommentService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public List<Comment> getCommentsWithReplies(Integer postId,Integer userId) {

        List<Comment> firstLevelComments = commentDao.selectFirstLevelCommentsByPostId(postId);
        List<Integer> comms = this.commentDao.getLike(userId);

        for (Comment comment : firstLevelComments) {
            if (comment.getUserId().equals(userId)&&comms.contains(comment.getCommentId())){
                comment.setIsLike(1);
            }
            else{
                comment.setIsLike(0);
            }
            loadRepliesRecursively(comment,userId,comms);
            String s = this.commentDao.selectUserName(comment.getUserId());
            String avator = this.commentDao.selectUserAvatar(comment.getUserId());
            comment.setUserName(s);
            comment.setAvatar(avator);
        }
        return firstLevelComments;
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

    private void loadRepliesRecursively(Comment comment,Integer userId,List<Integer> comm) {

        List<Comment> replies = commentDao.selectRepliesByParentId(comment.getCommentId());
        if (!replies.isEmpty()) {
            comment.setReplyList(replies);

            for (Comment reply : replies) {
                loadRepliesRecursively(reply,userId,comm);
                if (reply.getUserId().equals(userId)&&comm.contains(reply.getCommentId())){
                    reply.setIsLike(1);
                }
                else{
                    reply.setIsLike(0);
                }
                String s = this.commentDao.selectUserName(comment.getUserId());
                String avator = this.commentDao.selectUserAvatar(comment.getUserId());
                reply.setUserName(s);
                reply.setAvatar(avator);
            }
        }
    }
}
