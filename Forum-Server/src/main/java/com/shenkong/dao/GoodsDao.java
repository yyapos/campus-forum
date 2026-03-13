package com.shenkong.dao;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Goods;
import com.shenkong.entity.Goodstype;
import com.shenkong.entity.Model;
import com.shenkong.entity.ModelType;
import com.shenkong.vo.GoodsInfoVo;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/4  9:36
 * @Version: 1.0
 */
@Mapper
public interface GoodsDao extends BaseMapper<Goods> {

    default List<Integer> getAllGoodsIds() {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getDelflag, "0")
                .select(Goods::getGoodsId); // 只查goodsId字段，性能更高
        return this.selectObjs(wrapper).stream()
                .map(obj -> (Integer) obj)
                .toList();
    }
    Goods  showGoods(Integer id);
    String getType(Integer id);

    List<Integer> getModel(Integer id);

    @Select("select businessScopeIds from t_merchant where merchantId = #{merchantId}")
    List<String> getIdsByMerchanId(Integer merchantId);


    // 新增：查询商品关联的规格分类列表
    List<ModelType> getModelTypeListByGoodsId(@Param("goodsId") Integer goodsId);

    // 新增：查询指定分类下的规格列表
    List<Model> getModelListByModelTypeId(@Param("modelTypeId") Integer modelTypeId);


    /**
     * 通过商品类型id查询商品信息
     * @param goodsTypeId 商品类型id
     * @return 商品信息列表
     */
    List<Goods> getGoodsListByTypeId(Integer goodsTypeId);

    /**
     * 通过商户id查询该商家的所有商品详细信息（包含分类、主图、规格及其价格等）
     * 过滤条件：审核通过(status=2)、未删除(delflag=0)、已上架(shelfStatus=0)
     * @param merchantId 商户ID
     * @return 包含完整信息的商品VO列表
     */
    List<GoodsInfoVo> getGoodsListByMerchantId(@Param("merchantId") Integer merchantId);

    @Insert("insert into t_merchant_goods (merchantId, goodsId) values (#{merchantId}, #{goodsId})")
    void addGoodsAndMerchant(Integer goodsId, Integer merchantId);

    List<Goodstype> getGoodsTypes(List<String> businessIds);

    @Select("select goodsId from t_merchant_goods where merchantId = #{merchantId}")
    List<Integer> getGoodsIds(Integer merchantId);

    @Select("select rateValue from t_commissionrate where rateId = 2")
    BigDecimal getMerchantEarningRate();

    @Select("select rateValue from t_commissionrate where rateId = 1")
    BigDecimal getThePartnerEarningRate();

    @Select("select goodsId from t_merchant_goods where merchantId = #{merchantId}")
    Integer[] getGoodsIdsByMerchantId(Integer merchantId);
}
