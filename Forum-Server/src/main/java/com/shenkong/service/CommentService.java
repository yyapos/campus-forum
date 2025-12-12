package com.shenkong.service;

import com.shenkong.entity.Comment;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:39
 * @Version: 1.0
 */
@Service
public interface CommentService {
    List<Comment> getCommentsWithReplies(Integer postId);

    Result<Integer> addComment(Comment comment);

    String selectUserName(Integer postId);

    void addCommentAmount(Integer postId);

    void likeComment(Integer id);

    void unlikeComment(Integer id);
}
