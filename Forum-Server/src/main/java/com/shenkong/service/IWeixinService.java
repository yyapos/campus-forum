package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.WXAuth;
import com.shenkong.entity.Wxuser;
import com.shenkong.util.Result;

/**
 * @Author 写你的名字
 * @Date 2025/12/12 下午3:00 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
public interface IWeixinService extends IService<Wxuser> {
    String getSessionId(String code);

    Result authLogin(WXAuth wxAuth);
}
