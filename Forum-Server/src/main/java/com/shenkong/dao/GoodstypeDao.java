package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Goodstype;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface GoodstypeDao extends BaseMapper<Goodstype> {

    /**
     * 根据商家ID获取商家名称，用于自动创建主分类
     * 此处关联 t_merchant 表
     */
    @Select("SELECT merchantName FROM t_merchant WHERE merchantId = #{merchantId}")
    String selectMerchantNameById(@Param("merchantId") Integer merchantId);

    @Select("select tel from t_merchant where merchantId = #{merchantId}")
    String selectMerchantTelById(@Param("merchantId") Integer merchantId);

    @Update("update t_merchant set merchantName = #{merchantName} where merchantId = #{merchantId}")
    Integer updateMerchantNameById(@Param("merchantName") String rootTypeName, @Param("merchantId") Integer merchantId);

}
