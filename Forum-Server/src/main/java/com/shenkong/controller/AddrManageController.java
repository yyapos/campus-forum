package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.service.AddrManageService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * @Author 写你的名字
 * @Date 2025/12/18 下午8:48 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/addr_manage")
public class AddrManageController {
    @Autowired
    private AddrManageService addrManageService;
    @GetMapping("/personal_addr")
    public Result getAllAddr(@RequestBody Map<String,Integer> paramMap){
        Integer pageIndex =paramMap.get("pageIndex");
        Integer pageSize = paramMap.get("pageSize");
        Integer outUserId = paramMap.get("outUserId");
        Page<OrderUserAddress> page = new Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<OrderUserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderUserAddress::getOutUserId,outUserId)
                .eq(OrderUserAddress::getDelflag,'0');
        Page<OrderUserAddress> page1 = addrManageService.page(page, wrapper);
        return Result.success(page1);
    }
    @PostMapping("/addr_new")
    public Result insertAddr(@RequestBody OrderUserAddress orderUserAddress){
        return addrManageService.insertAddr(orderUserAddress);
    }
    @DeleteMapping("/addr_rm")
    public Result deleteAddr(@RequestParam Integer addrId){
        return addrManageService.deleteAddr(addrId);
    }
    @PutMapping("/addr_mod")
    public Result updateAddr(@RequestBody Map<String,Object> paramMap){
        return addrManageService.updateAddr(paramMap);
    }

}
