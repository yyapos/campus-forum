package com.shenkong.dao;

import com.shenkong.vo.CommodityVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2026/1/5 下午4:27 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface NearByCommodityDao{
    List<CommodityVO> getNearByCommodity(@Param("province") String province,@Param("city")String city,@Param("area") String area,@Param("keyword") String key);
}
