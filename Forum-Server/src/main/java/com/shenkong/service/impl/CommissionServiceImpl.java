package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.CommissionDao;
import com.shenkong.dto.CommissionDTO;
import com.shenkong.entity.Commission;
import com.shenkong.service.CommissionService;
import com.shenkong.util.Result;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommissionServiceImpl implements CommissionService {

    @Autowired
    private CommissionDao commissionDao;

    /**
     * 获取佣金列表
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 佣金列表
     */
    @Override
    public IPage<CommissionDTO> getCommissionList(Integer pageNum, Integer pageSize) {
        Page<Commission> page = new Page<>(pageNum, pageSize);
        // 查询顶级分类
        LambdaQueryWrapper<Commission> queryWrapper = new LambdaQueryWrapper<Commission>();
        queryWrapper.eq(Commission::getPreId,0);
        Page<Commission> preCommissionPage = commissionDao.selectPage(page, queryWrapper);
        // 顶级列表的id
        List<Integer> preCommissionIds = preCommissionPage.getRecords().stream()
                .map(Commission::getCommissionId)
                .collect(Collectors.toList());
        // 查询每个顶级列表下的子列表
        List<Commission> childrenCommissions = new ArrayList<>();
        if(!preCommissionIds.isEmpty()){
            LambdaQueryWrapper<Commission> subQueryWrapper = new LambdaQueryWrapper<Commission>();
            subQueryWrapper.in(Commission::getPreId, preCommissionIds);
            childrenCommissions = commissionDao.selectList(subQueryWrapper);
        }
        // Entity 转 DTO(顶级)
        List<CommissionDTO> commissionDTOs = convertEntityToDTO(preCommissionPage.getRecords());
        // Entity 转 DTO(子级)
        List<CommissionDTO> childCommissionDTOs = convertEntityToDTO(childrenCommissions);
        // 组装树形结构
        commissionDTOs.forEach(commissionDTO ->{
            List<CommissionDTO> childDTOs = childCommissionDTOs.stream()
                    .filter(child -> child.getPreId().equals(commissionDTO.getCommissionId()))
                    .collect(Collectors.toList());
            commissionDTO.setChildren(childDTOs);
        });

        // 将page的数据转换成DTO
        Page<CommissionDTO> commissionDTOPage = new Page<>(pageNum, pageSize);
        BeanUtils.copyProperties(preCommissionPage, commissionDTOPage,"records");
        commissionDTOPage.setRecords(commissionDTOs);

        return commissionDTOPage;
    }


    /**
     * Entity 转 DTO：将数据库实体转换为数据传输对象
     */
    private List<CommissionDTO> convertEntityToDTO(List<Commission> commissions) {
        return commissions.stream().map(commission -> {
            CommissionDTO dto = new CommissionDTO();
            BeanUtils.copyProperties(commission, dto);
            // 处理 preId 为 null 的情况
            dto.setPreId(commission.getPreId() == null ? 0 : commission.getPreId());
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
    private List<CommissionDTO> buildTree(List<CommissionDTO> allDTOList, Integer preId) {
        // 筛选当前父节点的直接子节点
        List<CommissionDTO> childrenDTO = allDTOList.stream()
                // 避免 preId 为 null 时的空指针
                .filter(dto -> preId.equals(dto.getPreId() != null ? dto.getPreId() : 0))
                .collect(Collectors.toList());
        // 递归为每个子节点设置子列表
        childrenDTO.forEach(child -> child.setChildren(buildTree(allDTOList, child.getCommissionId())));

        return childrenDTO;
    }

    /**
     * 删除服务
     * @param commissionId 服务Id
     * @return 删除结果
     */
    @Override
    @Transactional
    public Result<Integer> delCommission(Integer commissionId) {
        if (commissionId == null || commissionId <= 0){
            return Result.error("参数错误");
        }
        // 删除子分佣，同时删除子服务分类
        deletechildCommission(commissionId);

        UpdateWrapper<Commission> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("commissionId", commissionId)
                .set("delflag", "1");
        int row = commissionDao.update(null, updateWrapper);
        // 删除父服务分类
        commissionDao.delServices(commissionId);
        return row > 0 ? Result.success(row) : Result.error("删除失败");
    }

    /**
     * 递归删除子分类
     * @param preId 父服务Id
     */
    private void deletechildCommission(Integer preId) {
        // 查询当前父分类的子分类id
        List<Integer> childCommissionIds = getChildCommissionIds(preId);
        if(childCommissionIds == null || childCommissionIds.isEmpty()){
            return;
        }
        // 遍历子分类id，递归删除
        for(Integer childId : childCommissionIds){
            deletechildCommission(childId);
            UpdateWrapper<Commission> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("commissionId", childId)
                    .set("delflag", "1");
            commissionDao.update(null, updateWrapper);
            // 删除子服务分类
            commissionDao.delServices(childId);
        }

    }

    /**
     * 获取当前分类的所有子分类id
     * @param preId 父分类id
     * @return 子分类id列表
     */
    private List<Integer> getChildCommissionIds(Integer preId) {
        QueryWrapper<Commission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("preId", preId)
                .select("commissionId");
        List<Commission> childrenCommissions = commissionDao.selectList(queryWrapper);
        List<Integer> childIds = new ArrayList<>();
        for (Commission commission : childrenCommissions) {
            childIds.add(commission.getCommissionId());
        }
        return childIds;
    }


    /**
     * 修改服务分佣
     * @param commission  服务
     * @return 修改结果
     */
    @Override
    public Result<Integer> updateCommission(Commission commission) {
        if(commission == null){
            return Result.error("不能为空");
        }
        LambdaUpdateWrapper<Commission> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Commission::getCommissionId, commission.getCommissionId());

        if(commission.getCommissionName() != null){
            updateWrapper.set(Commission::getCommissionName, commission.getCommissionName());
        }
        if (commission.getPreId() != null){
            updateWrapper.set(Commission::getPreId, commission.getPreId());
        }
        if (commission.getCommissionRate() != null){
            updateWrapper.set(Commission::getCommissionRate, commission.getCommissionRate());
        }

        int row = commissionDao.update(commission, updateWrapper);
        return row > 0 ? Result.success(row) : Result.error("修改失败");
    }

    /**
     * 获取所有上级服务
     * @return 上级服务列表
     */
    @Override
    public Result<List<CommissionDTO>> getPreCommissionList() {
        LambdaQueryWrapper<Commission> queryWrapper = new LambdaQueryWrapper<Commission>()
                .eq(Commission::getPreId, 0);
        List<Commission> commissionList = commissionDao.selectList(queryWrapper);
        List<CommissionDTO> commissionDTOList = convertEntityToDTO(commissionList);
        return Result.success(commissionDTOList);
    }

    /**
     * 查询合伙人分佣比例
     * @return 分佣比例
     */
    @Override
    public Result<BigDecimal> selectPartnerCommissionRate() {
        BigDecimal commissionRate = commissionDao.selectPartnerCommissionRate();
        if(commissionRate != null){
            return Result.success(commissionRate);
        }else{
            return Result.error("查询失败/暂无合伙人分佣比例");
        }
    }
    /**
     * 修改所有合伙人分佣比例
     * @param commissionRate 分佣比例
     * @return 修改结果
     */
    @Override
    @Transactional (rollbackFor = Exception.class)
    public Result<Integer> updateAllPartnerCommissionRate(String commissionRate) {
        if(commissionRate != null && !commissionRate.trim().isEmpty()){ // 补空字符串校验
            // 获取默认商家分佣比例
            BigDecimal DefaultCommissionRate = commissionDao.selectDefaultCommissionRate();
            if(DefaultCommissionRate == null){
                return Result.error("请先设置默认商家分佣比例");
            }else{
                try { // 2. 加异常捕获，定位具体错误
                    // 转换为BigDecimal，避免String直接传入MyBatis的类型转换异常
                    BigDecimal commissionRateBig = new BigDecimal(commissionRate.trim()).setScale(2);
                    // 计算总的分佣比例
                    BigDecimal sum = DefaultCommissionRate.add(commissionRateBig);

                    // 可选：校验sum上限（比如不能超过0.9）
                    if(sum.compareTo(new BigDecimal("0.9")) > 0){
                        return Result.error("商家默认比例+合伙人新比例之和不能超过0.9（当前合计：" + sum + "）");
                    }

                    // 3. 传入BigDecimal给DAO，避免String转decimal的隐性异常
                    int row = commissionDao.updateAllPartnerCommissionRate(commissionRateBig);
                    return row > 0 ? Result.success(row) : Result.error("修改失败");
                } catch (Exception e) { // 捕获所有异常，打印具体原因
                    e.printStackTrace(); // 关键！打印完整异常栈，定位具体错误
                    return Result.error("修改失败：" + e.getMessage());
                }
            }
        }
        return Result.error("不能为空");
    }

}
