package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Wxuser;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author 写你的名字
 * @Date 2025/12/12 下午3:09 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface WxUserDao extends BaseMapper<Wxuser> {
}
