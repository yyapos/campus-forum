package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Notice;
import com.shenkong.service.NoticeService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  14:26
 * @Version: 1.0
 */
@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;
    @PostMapping("/addNotice")
    public Result<Integer> addNotice(@ModelAttribute Notice notice) throws IOException {
        return noticeService.addNotice(notice);
    }

    @GetMapping("/showAllNotice")
    public Result<IPage<Notice>> getGoodsList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        Result<IPage<Notice>> iPageResult = this.noticeService.showAllNotice(pageNum, pageSize);
        return iPageResult;
    }

    @RequestMapping("/deleteNotice")
    public Result<Integer> deleteNotice(@RequestParam Integer id){
        return this.noticeService.deleteNotcie(id);
    }

    @PostMapping("/updateNotice")
    public Result<Integer> updateNotice(@ModelAttribute Notice notice) throws IOException {
        Result<Integer> result = this.noticeService.updateNotice(notice);
        return result;
    }



}
