package com.shenkong.controller;

import com.shenkong.service.NearByCommodityService;
import com.shenkong.util.Result;
import com.shenkong.vo.CommodityVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2026/1/5 下午4:09 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/commodity")
public class NearbyMerchantController {
    @Autowired
    private NearByCommodityService nearByCommodityService;
    @GetMapping("/nearBy")
    public Result<List<CommodityVO>> getNearByCommodity(@RequestParam String province,@RequestParam String city,
    @RequestParam String area){
        return nearByCommodityService.getNearByCommodity(province,city,area);
    }
}
