package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.dto.PartnerIdNameDTO;
import com.shenkong.dto.RiderRuleDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.MerchantRate;
import com.shenkong.vo.ClassifyGoodsVO;
import com.shenkong.vo.MPVO;
import com.shenkong.vo.MerchantHeaderVO;
import com.shenkong.vo.MerchantOrderStatsVO;
import io.lettuce.core.dynamic.annotation.Key;
import org.apache.ibatis.annotations.MapKey;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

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
     * @param dictName 字典类型名称 (如 '审核组')
     * @return 字典ID
     */
    Integer getDictionaryIdByName(@Param("dictName") String dictName);

    /**
     * 根据字典类型ID和键值获取字典名称
     * @param typeId 字典类型ID
     * @param dKey 字典键值 (状态码，如'1','2','3')
     * @return 字典名称 (如'待审核','审核通过')
     */
    String getDictionaryName(@Param("typeId") Integer typeId, @Param("dKey") String dKey);

    /**
     * 一次性查询指定分类下的所有状态键值和名称
     * @param preId 上级ID
     * @return List<Map<String, String>> 包含 dkey 和 dictionaryName
     */
    @MapKey("dkey")
    List<Map<String, String>> getAllStatusNamesByPreId(@Param("preId") Integer preId);

    // 根据商家手机号查询当前商家的审核状态
    String getAuditStatusByTel(@Param("tel") String tel);

    List<MPVO> getPersonal(@Param("merchantId") Integer merchantId);

    List<ClassifyGoodsVO> selectFoodGoodsBaseVO(@Param("goodsTypeIds") List<Integer> goodsTypeIds);
// 获取商户的今日订单统计信息
    /**
     * 聚合查询今日订单统计
     * 根据字典表 dkey 划分：
     * 待支付：1
     * 已完成：4
     * 已支付：1 以外的所有有效状态 (2,3,4,5,6,7)
     */
    MerchantOrderStatsVO getTodayOrderStats(@Param("merchantId") Integer merchantId);



    // 获取商家部分信息（用户端点进商家选购外卖的头部信息）
    MerchantHeaderVO getMerchantHeaderInfo(@Param("merchantId") Integer merchantId);

    // 获取商家营业时间
    Merchant getMerchantBusinessHours(@Param("merchantId") Integer merchantId);

    // 获取配送费设置规则
    RiderRuleDTO selectRiderRule();


    // 商家，查询各部分的id
    /**
     * 根据经营范围名称列表批量查询对应的 ID 字符串
     * @param names 名称列表 (如: ["海鲜", "肉蛋"])
     * @return 逗号分隔的 ID 字符串 (如: "1,13")
     */
    String selectGoodstypeIdsByNames(@Param("names") List<String> names);


    @Update("update t_goodstype set goodsTypeName = #{goodsTypeName} where merchantId = #{merchantId} and preId = 0 and delflag = '0'")
    Integer updateMerchantName(@Param("goodsTypeName") String merchantName,@Param("merchantId") Integer merchantId);

    @Update("update t_goodstype set goodsTypeName = #{goodsTypeName} where goodsTypeName = #{tel} and preId = 0 and delflag = '0'")
    Integer updateMerName(@Param("goodsTypeName") String merchantName,@Param("tel") String tel);
}
