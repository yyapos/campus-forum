package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.PartnerCountDTO;
import com.shenkong.dto.PartnerCountSchoolDTO;
import com.shenkong.dto.PartnerSchoolDTO;
import com.shenkong.dto.SevenDayProfitDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 合伙人订单统计Dao
 */
@Mapper
public interface PartnerCountDao {

    //查询合伙人关联学校的订单统计
    IPage<PartnerCountDTO> selectSchoolOrderCountByPartnerId(
            Page<PartnerCountDTO> page,
            @Param("partnerId") Integer partnerId);
    //根据校区ID统计今日合伙人收益和订单数量
    PartnerCountSchoolDTO selectSchoolPartnerStatsBySchoolId(@Param("schoolId") Integer schoolId);

    //根据校区ID统计过去7天合伙人平均收益和平均订单数量
    PartnerCountSchoolDTO selectSevenDayAvgStatsBySchoolId(@Param("schoolId") Integer schoolId);
    //查询校区过去7天每日收益（含今天）
    List<SevenDayProfitDTO> selectSchoolSevenDayProfitBySchoolId(@Param("schoolId") Integer schoolId);
    //根据合伙人ID查询关联的有效校区列表
    List<PartnerSchoolDTO> selectSchoolListByPartnerId(@Param("partnerId") Integer partnerId);
}
