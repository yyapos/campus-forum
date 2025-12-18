package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.LogDao;
import com.shenkong.dao.OutUserDao;
import com.shenkong.dto.LogDTO;
import com.shenkong.entity.Log;
import com.shenkong.service.LogService;
import com.shenkong.util.Result;
import com.shenkong.vo.LogDDVO;
import com.shenkong.vo.LogVO;
import com.shenkong.vo.PageResult;
import jakarta.servlet.ServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

/**
 * @Author 写你的名字
 * @Date 2025/12/16 上午9:33 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Slf4j
@Service
public class LogServiceImpl extends ServiceImpl<LogDao, Log> implements LogService {
    @Autowired
    private OutUserDao outUserDao;
    @Autowired
    private LogDao logDao;

    @Override
    public Result<Log> reportLog(Log mylog) {

        if(Objects.isNull(mylog)){
            return Result.error("请求参数为空");
        }
        Integer outUserId = mylog.getOutUserId();
        if(outUserId==null){
            outUserId=0;
            mylog.setOutUserId(outUserId);
        }
        if(outUserId!=0){
            String isBlack = outUserDao.selectStatusById(outUserId);
            if(isBlack==null||"1".equals(isBlack)){
                return Result.error("用户不存在或用户已被拉黑");
            }
        }
        if (Objects.isNull(mylog.getContentType()) || Objects.isNull(mylog.getContentId())) {
            return Result.error("内容类型/ID不能为空");
        }
        String contentType = mylog.getContentType();
        List<String> list = Arrays.asList("论坛", "外卖");
        if(!list.contains(contentType)){
            return Result.error("内容类型不合法，仅支持‘论坛'和'外卖'");
        }

        try {
            boolean save = save(mylog);
            return save ? Result.success(mylog) : Result.error("上传失败，联系客服");
        }catch (Exception e){
            log.error("浏览记录上传失败，参数{}",mylog,e);
            return Result.error("上传失败,系统异常");
        }
    }

    @Override
    public Result<PageResult<LogVO>> showForumLog(LogDTO logDTO) {
        if(Objects.isNull(logDTO)){
            return Result.error("请求参数为空");
        }
        Integer outUserId = logDTO.getOutUserId();
        if(outUserId==null || outUserId== 0){
            return Result.error("请先登录后，查看用户的浏览记录");
        }
        String s = outUserDao.selectStatusById(outUserId);
        if(s==null||s.equals("1")){
            return Result.error("用户不存在或用户已被拉黑");
        }
        Integer pageIndex = logDTO.getPageIndex();
        Integer pageSize = logDTO.getPageSize();
        int start = (pageIndex - 1) * pageSize;
        Long total = logDao.getAllPostByLogCount(outUserId);
        if (total == 0) {
            PageResult<LogVO> emptyPage = PageResult.build(pageIndex, pageSize, 0L, Collections.emptyList());
            return Result.success(emptyPage);
        }
        List<LogVO> logList = logDao.getAllPostByLog(outUserId, start, pageSize);
        PageResult<LogVO> voPageResult = PageResult.build(pageIndex,pageSize,total,logList);
        return Result.success(voPageResult);
    }

    @Override
    public Result<PageResult<LogDDVO>> showDeliveryLog(LogDTO logDTO) {
        if(Objects.isNull(logDTO)){
            return Result.error("请求参数为空");
        }
        Integer outUserId = logDTO.getOutUserId();
        if(outUserId==null || outUserId== 0){
            return Result.error("请先登录后，查看用户的浏览记录");
        }
        String s = outUserDao.selectStatusById(outUserId);
        if(s==null||s.equals("1")){
            return Result.error("用户不存在或用户已被拉黑");
        }
        Integer pageIndex = logDTO.getPageIndex();
        Integer pageSize = logDTO.getPageSize();
        int start = (pageIndex - 1) * pageSize;
        Long allDDByLogCount = logDao.getAllDDByLogCount(outUserId);
        if (allDDByLogCount == 0) {
            PageResult<LogDDVO> emptyPage = PageResult.build(pageIndex, pageSize, 0L, Collections.emptyList());
            return Result.success(emptyPage);
        }
        List<LogDDVO> allDDByLog = logDao.getAllDDByLog(outUserId, start, pageSize);
        PageResult<LogDDVO> logDDVOPageResult = PageResult.build(pageIndex,pageSize,allDDByLogCount,allDDByLog);
        return Result.success(logDDVOPageResult);
    }
}
