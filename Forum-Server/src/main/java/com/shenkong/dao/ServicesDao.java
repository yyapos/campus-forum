package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Commission;
import com.shenkong.entity.Services;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ServicesDao extends BaseMapper<Services> {

    Integer addCommission(Commission commission);

    Integer delCommission(Integer commissionId);

    Integer updateCommission(
            @Param("commissionName") String commissionName,
            @Param("preId") Integer preId,
            @Param("serviceId") Integer serviceId
    );
}
