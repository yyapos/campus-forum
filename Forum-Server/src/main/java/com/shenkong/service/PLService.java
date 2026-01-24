package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.PInfoDTO;
import com.shenkong.dto.PLDTO;
import com.shenkong.entity.Partner;
import com.shenkong.util.Result;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @Author 写你的名字
 * @Date 2026/1/19 上午11:25 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */

public interface PLService extends IService<Partner> {
    Result login(PLDTO pldto);

    Result logout();

    Result register(PLDTO pldto);

    Result bePartner(Partner partner);

    Result uploadavatar(Integer partnerId,MultipartFile avatar) throws IOException;

    Result getMyInfo(Integer partnerId);

    Result updateMyInfo(PInfoDTO pInfoDTO);

    Result updateAvatar(Integer partnerId,MultipartFile avatar) throws IOException;

    Result getNewPartner(Integer partnerId);

    Result getMyNotice(Integer partnerId);
}
