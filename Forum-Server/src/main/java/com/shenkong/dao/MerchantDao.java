package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.PartnerIdNameDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.MerchantRate;
import io.lettuce.core.dynamic.annotation.Key;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface MerchantDao extends BaseMapper<Merchant> {

    /**
     * 添加商户分佣
     * @param merchantRate 商户分佣信息
     * @return 添加结果
     */
    Integer addMerchantRate(MerchantRate merchantRate);

    /**
     * 删除商户分佣
     * @param merchantName 商户名称
     * @return 删除结果
     */
    Integer delMerchantRate(@Param("merchantName") String merchantName);

    /**
     * 获取商户分佣比例
     * @param rateName 分佣名称
     * @return 分佣比例
     */
    BigDecimal getRateValue(@Param("rateName") String rateName);

    /**
     * 获取合伙人名称
     * @param partnerId 合伙人ID
     * @return 商户名称
     */
    String getPartnerName(@Param("partnerId") Integer partnerId);

    /**
     * 获取合伙人id及名称
     * @return 合伙人id及名称
     */
    List<PartnerIdNameDTO> getPartnerIdAndName();

    /**
     * 根据字典类型名称获取ID
     * @param typeName 字典类型名称 (如 '审核组')
     * @return 字典类型ID
     */
    Integer getDictionaryTypeIdByName(@Param("typeName") String typeName);

    /**
     * 根据字典类型ID和键值获取字典名称
     * @param typeId 字典类型ID
     * @param dKey 字典键值 (状态码，如'1','2','3')
     * @return 字典名称 (如'待审核','审核通过')
     */
    String getDictionaryName(@Param("typeId") Integer typeId, @Param("dKey") String dKey);

}
