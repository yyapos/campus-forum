package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Merchant;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 上午11:30 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface MLDao extends BaseMapper<Merchant> {
}
