package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Goods;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/4  9:36
 * @Version: 1.0
 */
@Mapper
public interface GoodsDao extends BaseMapper<Goods> {
    Goods  showGoods(Integer id);
    String getType(Integer id);

    List<Integer> getModel(Integer id);
}
