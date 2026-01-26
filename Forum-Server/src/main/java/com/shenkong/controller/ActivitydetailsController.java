package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Activitydetails;
import com.shenkong.service.ActivitydetailsService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  16:20
 * @Version: 1.0
 */
@RestController
@RequestMapping("/activitydetails")
public class ActivitydetailsController {

    @Autowired
    private ActivitydetailsService activitydetailsService;

    @RequestMapping("/joinActivity")
    public Result<Integer> joinActivity(@RequestBody Activitydetails activitydetails){
        return Result.success(this.activitydetailsService.joinActivity(activitydetails));
    }

    @RequestMapping("/showAll")
    public Result<IPage<Activitydetails>> showAll(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String tel,
            @RequestParam(required = false) String joinName,
            @RequestParam Integer id
    ){
        return this.activitydetailsService.showActivitydetails(pageNum,pageSize,tel,joinName,id);
    }



    @RequestMapping("/likeActivity")
    public Result<Integer> likeActivity(@RequestParam Integer id, @RequestParam Integer userId) {
        return Result.success(this.activitydetailsService.likeActivity(id, userId));
    }

    @RequestMapping("/unlikeActivity")
    public Result<Integer> unlikeActivity(@RequestParam Integer id, @RequestParam Integer userId) {
        return Result.success(this.activitydetailsService.unlikeActivity(id, userId));
    }

    @RequestMapping("/reviewActivityJoiner")
    public Result<Integer> reviewActivityJoiner(@RequestParam Integer id, @RequestParam Integer userId, @RequestParam Integer status) {
        return Result.success(this.activitydetailsService.reviewActivityJoiner(id, userId, status));
    }

    @RequestMapping("/showReviewJoiner")
    public Result<IPage<Activitydetails>> showReviewJoiner(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam Integer activityId
    ){
        return this.activitydetailsService.showActivityJoiner(pageNum,pageSize,activityId);
    }
}
