package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.shenkong.entity.Partner;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PartnerDao extends BaseMapper<Partner> {
    IPage<Partner> selectAllPartners(Integer pageNum, Integer pageSize);
}
