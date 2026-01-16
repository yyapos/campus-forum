package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.ServicesDTO;
import com.shenkong.entity.Services;
import com.shenkong.service.ServicesService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/services")
public class ServicesController {

    @Autowired
    private ServicesService servicesService;

    /**
     * 获取服务类列表
     * @return
     */
    @RequestMapping("/getServicesList")
    public Result<IPage<ServicesDTO>> getServicesList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ){
        IPage<ServicesDTO> servicesPage = servicesService.getServicesList(pageNum, pageSize);
        return Result.success(servicesPage);
    }

    /**
     * 获取服务类详情
     * @param serviceId
     * @return
     */
    @RequestMapping("/getServicesDetail")
    public Result<ServicesDTO> getServicesDetail(@RequestParam Integer serviceId){
        return  servicesService.getServicesDetail(serviceId);
    }

    /**
     * 删除服务类
     * @param serviceId
     * @return
     */
    @RequestMapping("/delServices")
    public Result<Integer> delServices(@RequestParam Integer serviceId){
        return servicesService.delServices(serviceId);
    }

    /**
     * 添加服务类
     * @param services
     * @return
     */
    @RequestMapping("/addServices")
    public Result<Integer> addServices(@RequestBody Services services){
        return servicesService.addServices(services);
    }

    /**
     * 修改服务类
     * @param services
     * @return
     */
    @RequestMapping("/updateServices")
    public Result<Integer> updateServices(@RequestBody Services services){
        return servicesService.updateServices(services);
    }

    /**
     * 获取父级服务类
     * @return
     */
    @RequestMapping("/getPreServices")
    public Result<List<ServicesDTO>> getPreServices(){
        return servicesService.getPreServices();
    }
}
