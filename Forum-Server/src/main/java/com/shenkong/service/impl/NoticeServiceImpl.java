package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.NoticeDao;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Notice;
import com.shenkong.service.NoticeService;
import com.shenkong.util.Result;
import com.shenkong.util.UploadUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  14:28
 * @Version: 1.0
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    @Autowired
    private UploadUtil uploadUtil;

    @Autowired
    private NoticeDao noticeDao;
    @Override
    public Result<Integer> addNotice(Notice notice) throws IOException {


        String picetureUrl = null;
        if(notice.getImg()!=null && !notice.getImg().isEmpty()){
            picetureUrl = this.uploadUtil.uploadAvatar(notice.getImg());
            notice.setPicture(picetureUrl);
        }
        int insert = this.noticeDao.insert(notice);
        return Result.success(insert);
    }

    @Override
    public Result<IPage<Notice>> showAllNotice(Integer pageNum, Integer pageSize) {
        Page<Notice> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notice::getDelflag, "0");
        Page<Notice> noticePage = this.noticeDao.selectPage(page, queryWrapper);
        return Result.success(noticePage);

    }

    @Override
    public Result<Integer> deleteNotcie(Integer id) {
        LambdaUpdateWrapper<Notice> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(Notice::getDelflag,"1")
                .eq(Notice::getNoticeId,id);
        return Result.success(this.noticeDao.update(lambdaUpdateWrapper));
    }

    @Override
    public Result<Integer> updateNotice(Notice notice) throws IOException {

        String picetureUrl = null;
        if(notice.getImg()!=null && !notice.getImg().isEmpty()){
            picetureUrl = this.uploadUtil.uploadAvatar(notice.getImg());
            notice.setPicture(picetureUrl);
        }
        LambdaUpdateWrapper<Notice> lambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        lambdaUpdateWrapper.set(notice.getNoticeName()!=null,Notice::getNoticeName,notice.getNoticeName())
                .set(notice.getPicture()!=null,Notice::getPicture,notice.getPicture())
                .set(notice.getIsShow()!=null,Notice::getIsShow,notice.getIsShow())
                .set(notice.getShowTime()!=null,Notice::getShowTime,notice.getShowTime())
                .eq(Notice::getNoticeId,notice.getNoticeId());
        int update = this.noticeDao.update(lambdaUpdateWrapper);
        return Result.success(update);
    }
}
