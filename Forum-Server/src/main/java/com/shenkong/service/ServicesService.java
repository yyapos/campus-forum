package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.ServicesDTO;
import com.shenkong.entity.Services;
import com.shenkong.util.Result;


import java.util.List;

public interface ServicesService {

    /**
     * 获取服务类列表
     * @return 服务类列表
     */
    IPage<ServicesDTO> getServicesList(Integer pageNum, Integer pageSize);

    /**
     * 获取服务类详情
     * @param serviceId 服务Id
     * @return 服务类详情
     */
    Result<ServicesDTO> getServicesDetail(Integer serviceId);

    /**
     * 删除服务
     * @param serviceId 服务Id
     * @return 删除结果
     */
    Result<Integer> delServices(Integer serviceId);

    /**
     * 添加服务
     * @param services  服务
     * @return 添加结果
     */
    Result<Integer> addServices(Services services);

    /**
     * 修改服务
     * @param services  服务
     * @return  修改结果
     */
    Result<Integer> updateServices(Services services);

    /**
     * 获取顶级服务类
     * @return 顶级服务类
     */
    Result<List<ServicesDTO>> getPreServices();
}
