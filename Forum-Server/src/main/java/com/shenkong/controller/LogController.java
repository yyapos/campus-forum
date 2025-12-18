package com.shenkong.controller;

import com.shenkong.dto.LogDTO;
import com.shenkong.entity.Log;
import com.shenkong.service.LogService;
import com.shenkong.util.Result;
import com.shenkong.vo.LogDDVO;
import com.shenkong.vo.LogVO;
import com.shenkong.vo.PageResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * @Author 写你的名字
 * @Date 2025/12/16 上午9:31 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/log")
public class LogController {
    @Autowired
    private LogService logService;
    @PostMapping("/report")
    public Result<Log> reportLog(@RequestBody Log log){
        log.setAccessTime(LocalDateTime.now());
        return logService.reportLog(log);
    }
    @PostMapping("/forum_history")
    public Result<PageResult<LogVO>> getPostLog(@RequestBody LogDTO logDTO){
        return logService.showForumLog(logDTO);
    }
    @PostMapping("/delivery_history")
    public Result<PageResult<LogDDVO>> getDDLog(@RequestBody LogDTO logDTO){
        return logService.showDeliveryLog(logDTO);
    }
}
