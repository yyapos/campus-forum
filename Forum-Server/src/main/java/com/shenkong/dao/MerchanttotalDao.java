package com.shenkong.dao;

import com.shenkong.dto.MerchantMonthiltotalDTO;
import com.shenkong.dto.MerchantYeartotalDTO;
import com.shenkong.dto.MerchantdailytotalDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface MerchanttotalDao{

    // ========== 月统计（分页） ==========
    List<MerchantMonthiltotalDTO> selectMonthTotalList(@Param("param") Map<String, Object> queryParam);
    Long selectMonthTotalCount(@Param("param") Map<String, Object> queryParam);

    // ========== 日详情（分页） ==========
    List<MerchantdailytotalDTO> selectDayDetailList(@Param("param") Map<String, Object> queryParam);
    Long selectDayDetailCount(@Param("param") Map<String, Object> queryParam);

    // ========== 年统计（分页） ==========
    List<MerchantYeartotalDTO> selectYearTotalList(@Param("param") Map<String, Object> queryParam);
    Long selectYearTotalCount(@Param("param") Map<String, Object> queryParam);

    // 校验商家有效性
    Boolean checkMerchantValid(@Param("merchantId") Integer merchantId);
}