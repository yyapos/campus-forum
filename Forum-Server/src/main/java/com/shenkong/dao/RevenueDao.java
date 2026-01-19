package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Order;
import com.shenkong.entity.PayHistory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2026/1/19  11:21
 * @Version: 1.0
 */
@Mapper
public interface RevenueDao  extends BaseMapper<Order> {
    /**
     * 根据合伙人ID获取商户ID
     * @param partnerId 合伙人ID
     * @return 商户ID
     */
    List<Integer> getMerchantIdByPartnerId(Integer partnerId);

     /**
     * 根据合伙人ID获取支付账号数
     * @param partnerId 合伙人ID
     * @return 支付账号数
     */
     @Select("select paymentAccount from t_partner where partnerId = #{partnerId}")
    String getAccountByPartnerId(Integer partnerId);

      /**
     * 根据支付账号数获取支付记录
     * @param payAccount 支付账号数
     * @return 支付记录
     */
      @Select("SELECT * FROM t_payhistory " +
              "WHERE receivingAccount = #{payAccount} " +
              "AND payTime LIKE CONCAT(#{payTime}, '%')")
    List<PayHistory> getHistoryByPayAccount(String payAccount,String payTime);


    @Select("select * from t_payhistory where receivingAccount = #{payAccount}")
    List<PayHistory> getHistoryByPayAccountAll(String payAccount);
}
