package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.RiderNoticeDTO;
import com.shenkong.service.RiderUserService;
import com.shenkong.service.UsualNoticeService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
@RestController
@RequestMapping(("/usual"))
public class UsualNoticeController {
    @Autowired
    private RiderUserService riderUserService;
    @Autowired
    private UsualNoticeService usualNoticeService;
    // 查询所有通知列表
    @RequestMapping("/noticeAllList")
    public Result<IPage<RiderNoticeDTO>> getNoticeAllList(@RequestBody Map<String, Object> paramMap) {
        // 分页参数兜底（忽略其他参数，格式错误则用默认值）
        Integer pageNum = 1;
        Integer pageSize = 10;
        try {
            if (paramMap.get("pageNum") != null) {
                pageNum = Integer.parseInt(paramMap.get("pageNum").toString());
            }
            if (paramMap.get("pageSize") != null) {
                pageSize = Integer.parseInt(paramMap.get("pageSize").toString());
            }
        } catch (Exception e) {
            // 忽略参数转换错误，使用默认分页值
        }
        return usualNoticeService.getNoticeAllList(pageNum, pageSize);
    }

    // 查询单条通知详情
    @RequestMapping("/noticeAllDetail")
    public Result<RiderNoticeDTO> getNoticeAllDetail(@RequestBody Map<String, Object> paramMap) {
        Integer noticeId = null;
        try {
            noticeId = Integer.parseInt(paramMap.get("noticeId").toString());
        } catch (Exception e) {
            return Result.error("通知ID格式错误，必须为整数");
        }
        return usualNoticeService.getNoticeAllDetail(noticeId);
    }
}
