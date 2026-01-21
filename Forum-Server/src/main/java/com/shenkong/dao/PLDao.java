package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.PNotice;
import com.shenkong.entity.Partner;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2026/1/19 上午11:22 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface PLDao extends BaseMapper<Partner> {
    List<PNotice> getAllNotice(@Param("partnerId") Integer partnerId);
}
