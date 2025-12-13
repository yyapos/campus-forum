package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Activity;
import com.shenkong.entity.Post;
import com.shenkong.service.ActivityService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  15:10
 * @Version: 1.0
 */
@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @RequestMapping("/addActivity")
    public Result<Integer> addActiivity(@RequestBody Activity activity){
        return this.activityService.addActivity(activity);
    }

    @RequestMapping("/showAllActivity")
    public Result<IPage<Activity>>  showAllActivity(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ){
        Result<IPage<Activity>> iPageResult = this.activityService.showAllActivity(pageNum, pageSize);
        return iPageResult;
    }

    @RequestMapping("/updateActivity")
    public Result<Integer> updateActivity(@RequestBody Activity activity){
        Result<Integer> result = this.activityService.updateActivity(activity);
        return result;
    }

    @RequestMapping("/selectOneActivity")
    public Result<Activity> selectOneActivity(@RequestParam Integer id){
        return this.activityService.selectOneActivity(id);
    }



}
