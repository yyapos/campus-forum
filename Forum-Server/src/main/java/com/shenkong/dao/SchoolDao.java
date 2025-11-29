package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;

import com.shenkong.entity.School;
import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

@Mapper
public interface SchoolDao extends BaseMapper<School> {
    IPage<Map<String,Object>> selectAllSchool(IPage<Map<String,Object>> page);
}
