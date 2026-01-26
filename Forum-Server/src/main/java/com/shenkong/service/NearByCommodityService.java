package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.util.Result;
import com.shenkong.vo.CommodityVO;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2026/1/5 下午4:14 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
public interface NearByCommodityService {
    Result<List<CommodityVO>> getNearByCommodity(String province,String city,String area,String key);
}
