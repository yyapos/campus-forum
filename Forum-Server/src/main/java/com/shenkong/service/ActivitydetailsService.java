package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Activitydetails;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:21
 * @Version: 1.0
 */
@Service
public interface ActivitydetailsService {

    Result<IPage<Activitydetails>> showActivitydetails(Integer pageNum,Integer pageSize,String tel,String joinName,Integer id);

    Integer likeActivity(Integer id, Integer userId);
    Integer unlikeActivity(Integer id, Integer userId);

    Integer joinActivity(Activitydetails activitydetails);

    Integer  reviewActivityJoiner(Integer id, Integer userId, Integer status);

    Result<IPage<Activitydetails>> showActivityJoiner(Integer pageNum, Integer pageSize, Integer activityId);
}
