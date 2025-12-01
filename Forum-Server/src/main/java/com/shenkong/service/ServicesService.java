package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.ServicesDTO;
import com.shenkong.entity.Services;
import com.shenkong.util.Result;


import java.util.List;

public interface ServicesService {

    /**
     * 获取服务类列表
     * @return
     */
    IPage<ServicesDTO> getServicesList(Integer pageNum, Integer pageSize);

    /**
     * 删除服务
     * @param serviceId
     * @return
     */
    Result<Integer> delServices(Integer serviceId);

    /**
     * 添加服务
     * @param services
     * @return
     */
    Result<Integer> addServices(Services services);

    /**
     * 修改服务
     * @param services
     * @return
     */
    Result<Integer> updateServices(Services services);

    /**
     * 获取顶级服务类
     * @return
     */
    Result<List<ServicesDTO>> getPreServices();
}
