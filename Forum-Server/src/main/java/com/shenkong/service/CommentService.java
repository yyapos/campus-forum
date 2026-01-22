package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Comment;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  17:39
 * @Version: 1.0
 */
@Service
public interface CommentService {
    List<Comment> getCommentsWithReplies(Integer postId, Integer userId,Integer pageNum,Integer pageSize);

    Result<Integer> addComment(Comment comment);

    String selectUserName(Integer postId);

    void addCommentAmount(Integer postId);

    void likeComment(Integer id,Integer userId);

    void unlikeComment(Integer id,Integer userId);

    Result<Map<String,Object>> listsMain(Integer id, Integer userId, Integer pageNum, Integer pageSize);

    String selectCommentName(Integer parentId);


    Integer selectCommentId(Integer parentId);

    Integer getTotal(Integer postId);

    Result<IPage<Comment>> showMyComment(Integer pageNum, Integer pageSize, Integer userId);

}
