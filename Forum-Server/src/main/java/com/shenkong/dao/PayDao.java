package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Pay;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/2  11:18
 * @Version: 1.0
 */
@Mapper
public interface PayDao extends BaseMapper<Pay> {

    @Update("update t_pay set delflag = 1 where payId = #{id}")
    int deletePay(int id);

     /**
     * 根据支付ID查询支付信息
     */
    @Select("select * from t_pay where payId = #{id}")
    Pay selectPayById(int id);

}
