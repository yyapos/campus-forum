package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.entity.Notice;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/8  14:27
 * @Version: 1.0
 */
@Service
public interface NoticeService {
    Result<Integer> addNotice(Notice notice) throws IOException;

    Result<IPage<Notice>> showAllNotice(Integer pageNum, Integer pageSize);

    Result<Integer> deleteNotcie(Integer id);

    Result<Integer> updateNotice(Notice notice) throws IOException;
}
