package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Activity;
import com.shenkong.entity.Post;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  15:11
 * @Version: 1.0
 */
@Service
public interface ActivityService {
    Result<Integer> addActivity(Activity activity);

    Result<IPage<Activity>> showAllActivity(Integer pageNum, Integer  pageSize,Integer outUserId);

     Result<Integer> updateActivity(Activity activity);


    Result<Activity> selectOneActivity(Integer id, Integer outUserId);

    Result<Object> showMyActivity(Integer pageNum, Integer pageSize, Integer outUserId);

    Result<Object> showMyCreatedActivity(Integer pageNum, Integer pageSize, Integer outUserId);

    Result<Map<String, Object>> showAdminActivity(Integer pageNum, Integer pageSize);

    Activity getById(Integer activityId);
}

