package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.ServicesDao;
import com.shenkong.dto.ServicesDTO;
import com.shenkong.entity.Commission;
import com.shenkong.entity.Services;
import com.shenkong.service.ServicesService;
import com.shenkong.util.Result;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicesServiceImpl implements ServicesService {

    @Autowired
    private ServicesDao servicesDao;

    /**
     * 获取服务类列表
     * @return 列表
     */
    @Override
    public IPage<ServicesDTO> getServicesList(Integer pageNum, Integer pageSize) {
        Page<Services> page = new Page<>(pageNum, pageSize);
        // 查询顶级分类
        LambdaQueryWrapper<Services> queryWrapper = new LambdaQueryWrapper<Services>();
        queryWrapper.eq(Services::getPreId,0)
                .orderByAsc(Services::getSort);
        Page<Services> preServicesPage = servicesDao.selectPage(page,queryWrapper);

        // 顶级列表的id
        List<Integer> preServiceIds = preServicesPage.getRecords().stream()
                .map(Services::getServiceId) // 提取每个顶级分类的serviceId
                .collect(Collectors.toList());
        // 查询每个顶级列表下的子列表
        List<Services> childServices = new ArrayList<>();
        if(!preServiceIds.isEmpty()){
            LambdaQueryWrapper<Services> subQueryWrapper = new LambdaQueryWrapper<Services>();
            subQueryWrapper.in(Services::getPreId, preServiceIds)
                    .orderByAsc(Services::getSort);
            childServices = servicesDao.selectList(subQueryWrapper);
        }
        // Entity 转 DTO (仅顶级)
        List<ServicesDTO> preServiceDTOs = convertEntityToDTO(preServicesPage.getRecords());
        // Entity 转 DTO (仅子级)
        List<ServicesDTO> childServiceDTOs = convertEntityToDTO(childServices);
        // 组装树形结构
        preServiceDTOs.forEach(preDTO ->{
            List<ServicesDTO> childDTOs = childServiceDTOs.stream()
                    .filter(childDTO ->  preDTO.getServiceId().equals(childDTO.getPreId()))
                    .collect(Collectors.toList());
            preDTO.setChildren(childDTOs);
        });
        // 将page的service转成DTO
        Page<ServicesDTO> servicesDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(preServicesPage, servicesDTOPage, "records");
        servicesDTOPage.setRecords(preServiceDTOs);

        return servicesDTOPage;
    }

    /**
     * Entity 转 DTO：将数据库实体转换为数据传输对象
     */
    private List<ServicesDTO> convertEntityToDTO(List<Services> services) {
        return services.stream().map(service -> {
            ServicesDTO dto = new ServicesDTO();
            BeanUtils.copyProperties(service, dto);
            // 处理 preId 为 null 的情况
            dto.setPreId(service.getPreId() == null ? 0 : service.getPreId());
            dto.setChildren(new ArrayList<>()); // 初始化子列表，避免 null
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * 递归构建树形结构
     * @param allDTOList 所有 DTO 列表
     * @param preId 父节点 ID（顶级为 0）
     * @return 当前父节点的所有子节点（含子 节点的子节点）
     */
    private List<ServicesDTO> buildTree(List<ServicesDTO> allDTOList, Integer preId) {
        // 筛选当前父节点的直接子节点
        List<ServicesDTO> childrenDTO = allDTOList.stream()
                // 避免 preId 为 null 时的空指针
                .filter(dto -> preId.equals(dto.getPreId() != null ? dto.getPreId() : 0))
                .collect(Collectors.toList());
        // 递归为每个子节点设置子列表
        childrenDTO.forEach(child -> child.setChildren(buildTree(allDTOList, child.getServiceId())));
        // 按 sort 字段升序排序
        childrenDTO.sort(Comparator.comparingInt(ServicesDTO::getSort));

        return childrenDTO;
    }

    /**
     * 获取服务类详情
     * @param serviceId 服务类ID
     * @return 服务类详情
     */
    @Override
    public Result<ServicesDTO> getServicesDetail(Integer serviceId) {
        Services services = servicesDao.selectById(serviceId);
        if(services != null){
            ServicesDTO servicesDTO = new ServicesDTO();
            BeanUtils.copyProperties(services, servicesDTO);
            return Result.success(servicesDTO);
        }
        return Result.error("服务类不存在");
    }


    /**
     * 删除服务类
     * @param serviceId 服务类ID
     * @return 删除结果
     */
    @Override
    @Transactional
    public Result<Integer> delServices(Integer serviceId) {
        if(serviceId == null || serviceId <= 0){
            return Result.error("参数错误");
        }
        // 递归删除子服务分类及其分佣
        deleteChildServices(serviceId);

        UpdateWrapper<Services> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("serviceId", serviceId)
                .set("delflag", "1");
        int row = servicesDao.update(null, updateWrapper);

        // 删除父级分佣
        servicesDao.delCommission(serviceId);


        return row > 0 ? Result. success(row) : Result.error("删除失败");
    }

    /**
     * 递归删除子分类
     */
    private void deleteChildServices(Integer preId) {
        // 1. 查询当前父分类的直接子分类ID（只查未删除的）
        List<Integer> childServiceIds = getChildServiceIds(preId);
        if (childServiceIds == null || childServiceIds.isEmpty()) {
            return; // 没有子分类，直接返回
        }

        // 2. 遍历子分类ID，递归删除
        for (Integer childId : childServiceIds) {
            deleteChildServices(childId); // 递归删除子分类的子子孙孙
            // 软删除当前子分类
            UpdateWrapper<Services> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("serviceId", childId)
                    .set("delflag", "1");
            servicesDao.update(null, updateWrapper);
            // 删除当前子分类的分佣
            servicesDao.delCommission(childId);
        }
    }

    /**
     * 查询当前父分类的直接子分类ID
     */
    private List<Integer> getChildServiceIds(Integer preId) {
        QueryWrapper<Services> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("preId", preId)   // 父ID匹配
                .select("serviceId");

        List<Services> childServices = servicesDao.selectList(queryWrapper);
        List<Integer> childIds = new ArrayList<>();
        for (Services service : childServices) {
            childIds.add(service.getServiceId());
        }
        return childIds;
    }

    /**
     * 添加服务类/名
     * @param services 服务类/名
     * @return 添加结果
     */
    @Override
    @Transactional
    public Result<Integer> addServices(Services services) {
        if(services == null){
            return Result.error("不能为空");
        }
        String serviceName = services.getServiceName();
        if (serviceName == null || serviceName.trim().isEmpty()) {
            return Result.error("名称不能为空");
        }

        services.setServiceName(serviceName.trim());

        Integer preId = services.getPreId();
        if (preId == null || preId < 0) {
            return Result.error("上级ID不能为空（主分类填0，子服务填主分类ID）");
        }
        if (preId == 0) {
            // 校验：主分类名称全局唯一（顶级分类之间不重复）
            LambdaQueryWrapper<Services> mainNameQuery = new LambdaQueryWrapper<Services>()
                    .eq(Services::getServiceName, serviceName.trim())
                    .eq(Services::getPreId, 0); // 仅校验顶级分类
            long mainNameCount = servicesDao.selectCount(mainNameQuery);
            if (mainNameCount > 0) {
                return Result.error("已存在同名主分类，请更换名称");
            }
        }else {
            LambdaQueryWrapper<Services> subNameQuery = new LambdaQueryWrapper<Services>()
                    .eq(Services::getServiceName, serviceName.trim())
                    .eq(Services::getPreId, preId); // 同一主分类下
            long subNameCount = servicesDao.selectCount(subNameQuery);
            if (subNameCount > 0) {
                return Result.error("该主分类下已存在同名子服务，请更换名称");
            }
        }
        int row = servicesDao.insert(services);

        if (row <= 0) {
            return Result.error("添加服务分类失败");
        }

        Commission commission = new Commission();
        commission.setCommissionId(services.getServiceId());
        commission.setCommissionName(services.getServiceName());
        commission.setPreId(services.getPreId());
        // 添加分佣
        servicesDao.addCommission(commission);

        return row > 0 ? Result.success(row) : Result.error("添加失败");
    }

    /**
     * 修改服务类/名
     * @param services 修改的实体
     * @return 修改的行数
     */
    @Override
    public Result<Integer> updateServices(Services services) {
        if (services.getServiceId() == null) {
            return Result.error("serviceId不能为空");
        }

        // 构造动态更新语句
        LambdaUpdateWrapper<Services> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Services::getServiceId, services.getServiceId());

        // 只更新非 null 字段
        if (services.getServiceName() != null) {
            wrapper.set(Services::getServiceName, services.getServiceName());
        }
        if (services.getSort() != null) {
            wrapper.set(Services::getSort, services.getSort());
        }
        if (services.getStatus() != null) {
            wrapper.set(Services::getStatus, services.getStatus());
        }
        if (services.getIsOfflineTransaction() != null) {
            wrapper.set(Services::getIsOfflineTransaction, services.getIsOfflineTransaction());
        }
        if (services.getPreId() != null) {
            wrapper.set(Services::getPreId, services.getPreId());
        }

        int row = servicesDao.update(null, wrapper);

        String newServiceName = services.getServiceName();
        Integer newPreId = services.getPreId();
        if(newServiceName != null || newPreId != null){
            int updateCommission = servicesDao.updateCommission(newServiceName, newPreId, services.getServiceId());
        }


        return row > 0 ? Result.success(row) : Result.error("修改失败");
    }

    /**
     * 获取顶级服务类
     * @return 顶级服务类
     */
    @Override
    public Result<List<ServicesDTO>> getPreServices() {
        LambdaQueryWrapper<Services> queryWrapper = new LambdaQueryWrapper<Services>()
                .eq(Services::getPreId, 0); // 仅查询顶级分类
        List<Services> services = servicesDao.selectList(queryWrapper);
        List<ServicesDTO> servicesDTOPre = convertEntityToDTO(services);
        return Result.success(servicesDTOPre);
    }


}
