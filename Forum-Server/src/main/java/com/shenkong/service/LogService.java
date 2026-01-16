package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.LogDTO;
import com.shenkong.entity.Log;
import com.shenkong.util.Result;
import com.shenkong.vo.LogDDVO;
import com.shenkong.vo.LogVO;
import com.shenkong.vo.PageResult;
import org.springframework.stereotype.Service;

/**
 * @Author 写你的名字
 * @Date 2025/12/16 上午9:32 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */

public interface LogService extends IService<Log> {
    Result<Log> reportLog(Log log);
    Result<PageResult<LogVO>>  showForumLog(LogDTO logDTO);
    Result<PageResult<LogDDVO>> showDeliveryLog(LogDTO logDTO);
}
