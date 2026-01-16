package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.MLDTD;
import com.shenkong.dto.MerchantDTO;
import com.shenkong.entity.Merchant;
import com.shenkong.util.Result;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 上午11:28 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */

public interface MLService extends IService<Merchant> {

    Result login(MLDTD mldtd);
    Result logout();

    Result register(MLDTD mldtd);
}
