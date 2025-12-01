package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.CommissionDTO;
import com.shenkong.entity.Commission;
import com.shenkong.util.Result;

import java.math.BigDecimal;
import java.util.List;

public interface CommissionService {

    /**
     * 获取分佣列表(服务项目的分佣)
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分佣列表
     */
    IPage<CommissionDTO> getCommissionList(Integer pageNum, Integer pageSize);

    /**
     * 删除分佣
     * @param commissionId 分佣Id
     * @return 删除结果
     */
    Result<Integer> delCommission(Integer commissionId);

    /**
     * 添加分佣
     * @param commission 分佣
     * @return 添加结果
     */
    Result<Integer> addCommission(Commission commission);

    /**
     * 修改分佣
     * @param commission 分佣
     * @return 修改结果
     */
    Result<Integer> updateCommission(Commission commission);

    /**
     * 获取顶级分佣列表
     * @return 顶级分佣列表
     */
    Result<List<CommissionDTO>> getPreCommissionList();

    /**
     * 查询合伙人分佣比例
     */
    Result<BigDecimal> selectPartnerCommissionRate();

    /**
     * 修改所有合伙人分佣比例
     */
    Result<Integer> updateAllPartnerCommissionRate(BigDecimal commissionRate);
}
