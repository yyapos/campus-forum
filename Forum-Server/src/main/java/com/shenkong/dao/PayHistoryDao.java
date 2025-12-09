package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.PayHistory;
import com.shenkong.util.Result;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/3  14:52
 * @Version: 1.0
 */
@Mapper
public interface PayHistoryDao  extends BaseMapper<PayHistory> {

    @Select("select count(*) as total from t_payhistory")
    int getTotal();
    List<PayHistory> payhistoryList(Integer pageNum, Integer pageSize);

    int addPayHistory(PayHistory payHistory);

    @Select("select paymentAccount from t_pay where payId = #{id}")
    String selectNameById(Integer id);
}
