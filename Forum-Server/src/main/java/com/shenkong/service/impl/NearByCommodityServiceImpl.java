package com.shenkong.service.impl;

import com.shenkong.dao.NearByCommodityDao;
import com.shenkong.service.NearByCommodityService;
import com.shenkong.util.Result;
import com.shenkong.vo.CommodityVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2026/1/5 下午4:53 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public class NearByCommodityServiceImpl implements NearByCommodityService {
    @Autowired
    private NearByCommodityDao nearByCommodityDao;
    @Override
    public Result<List<CommodityVO>> getNearByCommodity(String province,String city,String area,String key) {
        //找到这个校区所在的区
        if(!StringUtils.hasText(area) || !StringUtils.hasText(province)|| !StringUtils.hasText(city)){
            return Result.error("地址传入失败");
        }
        List<CommodityVO> nearByCommodity = nearByCommodityDao.getNearByCommodity(province,city,area,key);
        nearByCommodity.stream().forEach(commodityVO -> commodityVO.setDeliveryFee(new BigDecimal("5.00")));
        return Result.success(nearByCommodity);
    }
}
