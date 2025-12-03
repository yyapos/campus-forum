package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Commission;
import com.shenkong.entity.Services;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ServicesDao extends BaseMapper<Services> {

    Integer addCommission(Commission commission);

    Integer delCommission(Integer commissionId);
}
