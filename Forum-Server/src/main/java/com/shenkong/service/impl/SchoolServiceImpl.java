package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.SchoolDao;
import com.shenkong.entity.School;
import com.shenkong.service.SchoolService;
import com.shenkong.util.Result;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class SchoolServiceImpl extends ServiceImpl<SchoolDao, School> implements SchoolService {

    @Override
    @Transactional
    public Result<IPage<Map<String,Object>>> getAllSchool(Integer pageNum, Integer pageSize) {
        IPage<Map<String,Object>> page = new Page<>(pageNum,pageSize);
        IPage<Map<String,Object>> resultPage = baseMapper.selectAllSchool(page);
        return Result.success(resultPage);
    }
}
