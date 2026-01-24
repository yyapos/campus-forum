package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderUserDao;
import com.shenkong.dao.UsualNoticeDao;
import com.shenkong.dto.RiderNoticeDTO;
import com.shenkong.entity.RiderNotice;
import com.shenkong.service.UsualNoticeService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class UsualNoticeSerivceImpl implements UsualNoticeService {
    // 通知类型映射
    private static final Map<Integer, String> NOTICE_TYPE_MAP = new HashMap<>();
    static {
        NOTICE_TYPE_MAP.put(1, "系统通知");
        NOTICE_TYPE_MAP.put(2, "订单通知");
        NOTICE_TYPE_MAP.put(3, "提现通知");
    }
    @Autowired
    private UsualNoticeDao usualNoticeDao;
    @Autowired
    private RiderUserDao riderUserDao;
    // 查询所有通知列表
    @Override
    public Result<IPage<RiderNoticeDTO>> getNoticeAllList(Integer pageNum, Integer pageSize) {
        // 分页参数兜底
        if (pageNum == null || pageNum < 1) {
            pageNum = 1;
        }
        if (pageSize == null || pageSize < 1) {
            pageSize = 10;
        }

        Page<RiderNotice> noticePage = new Page<>(pageNum, pageSize);
        // 调用Dao层查询所有通知的方法（去掉骑手ID条件）
        IPage<RiderNotice> resultPage = usualNoticeDao.selectNoticeAllList(noticePage);

        // 转换为DTO（包含noticeTypeName）
        IPage<RiderNoticeDTO> dtoPage = new Page<>();
        BeanUtils.copyProperties(resultPage, dtoPage);
        dtoPage.setRecords(resultPage.getRecords().stream().map(notice -> {
            RiderNoticeDTO dto = new RiderNoticeDTO();
            BeanUtils.copyProperties(notice, dto);
            // 映射通知类型名称
            dto.setNoticeTypeName(NOTICE_TYPE_MAP.getOrDefault(notice.getNoticeType(), "未知通知"));
            return dto;
        }).collect(Collectors.toList()));

        return Result.success(dtoPage);
    }

    // 查询单条通知详情
    @Override
    public Result<RiderNoticeDTO> getNoticeAllDetail(Integer noticeId) {
        // 仅校验通知ID格式
        if (noticeId == null || noticeId < 1) {
            return Result.error("通知ID不能为空且必须为正整数");
        }

        // 查询通知（复用原有Dao方法）
        RiderNotice notice = riderUserDao.selectNoticeById(noticeId);
        if (notice == null) {
            return Result.error("通知不存在或已删除");
        }

        // 转换为DTO（包含noticeTypeName）
        RiderNoticeDTO dto = new RiderNoticeDTO();
        BeanUtils.copyProperties(notice, dto);
        dto.setNoticeTypeName(NOTICE_TYPE_MAP.getOrDefault(notice.getNoticeType(), "未知通知"));

        return Result.success(dto);
    }
}
