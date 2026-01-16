package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.WXAuth;
import com.shenkong.dto.WxDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.util.Result;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @Author 写你的名字
 * @Date 2025/12/12 下午3:00 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
public interface IWeixinService extends IService<Outuser> {
    String getSessionId(String code);

    Result authLogin(WXAuth wxAuth);

    Result updatePersonal(WxDTO wxDTO) ;
    Result getAllSchool();

    Result getAllMoney(Integer outUserId);

    Result uploadAvatar(Integer outUserId, MultipartFile avatar) throws IOException;
}
