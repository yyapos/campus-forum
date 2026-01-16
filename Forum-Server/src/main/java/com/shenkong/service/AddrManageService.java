package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.util.Result;
import com.shenkong.vo.AddrVO;

import java.util.List;
import java.util.Map;

/**
 * @Author 写你的名字
 * @Date 2025/12/18 下午8:50 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
public interface AddrManageService extends IService<OrderUserAddress> {
    Result<AddrVO> insertAddr(OrderUserAddress orderUserAddress);

    Result deleteAddr(Integer addrId);

    Result updateAddr(Map<String,Object> paramMap);

}
