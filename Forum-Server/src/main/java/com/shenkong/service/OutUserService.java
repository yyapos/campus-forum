package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.OutUserDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.util.Result;
import com.shenkong.vo.OutuserVO;
import com.shenkong.vo.PageResult;
import org.springframework.stereotype.Service;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午2:08 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */

public interface OutUserService extends IService<Outuser> {
    Result<PageResult<OutuserVO>> getList(Integer pageIndex, Integer pageSize);

    Result<PageResult<OutuserVO>> queryOutUser(OutUserDTO outuser);

    Result updateOutuser(Outuser outuser);

    Result<PageResult<OutuserVO>> getBlackUser(Integer pageIndex, Integer pageSize);

    Result updateBlack(Outuser outuser);

    Result<PageResult<OutuserVO>> queryBlackUser(OutUserDTO outuser);
}
