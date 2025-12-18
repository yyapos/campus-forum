package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.LogDTO;
import com.shenkong.entity.Log;
import com.shenkong.vo.LogDDVO;
import com.shenkong.vo.LogVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/16 上午9:33 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface LogDao extends BaseMapper<Log> {
   List<LogVO> getAllPostByLog(@Param("outUserId") Integer outUserId, @Param("pageIndex") Integer pageIndex, @Param("pageSize") Integer pageSize);
   Long getAllPostByLogCount(Integer outUserId);
   List<LogDDVO> getAllDDByLog(@Param("outUserId") Integer outUserId,@Param("pageIndex") Integer pageIndex,@Param("pageSize")Integer pageSize);
   Long getAllDDByLogCount(Integer outUserId);
}
