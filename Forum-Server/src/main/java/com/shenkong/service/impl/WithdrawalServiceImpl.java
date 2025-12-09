package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.OutUserDao;
import com.shenkong.dao.WithdrawalDao;
import com.shenkong.dto.WithdrawalDTO;
import com.shenkong.entity.Outuser;
import com.shenkong.entity.Withdrawal;
import com.shenkong.service.WithdrawalService;
import com.shenkong.util.Result;

import com.shenkong.vo.WithdrawalVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午5:53 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public class WithdrawalServiceImpl extends ServiceImpl<WithdrawalDao, Withdrawal> implements WithdrawalService {
    @Autowired
    private WithdrawalDao withdrawalDao;
    @Override
    public Result withdrawalList(Integer pageIndex, Integer pageSize) {
        Page<WithdrawalVO> page = new Page<>(pageIndex,pageSize);
        IPage<WithdrawalVO> list = withdrawalDao.getList(page);

        return Result.success(list);
    }

    @Override
    public Result updateWithdrawal(Withdrawal withdrawal) {
        if(withdrawal==null){
            throw new IllegalArgumentException("记录不存在");
        }
        Integer opId = withdrawal.getOpId();
        if (opId == null || opId <= 0) {
            throw new IllegalArgumentException("提现记录ID不能为空");
        }
        String status = withdrawal.getStatus();
        if (status == null) {
            throw new IllegalArgumentException("审核状态不合法（仅支持：1-待审核、2-审核通过、3-审核不通过）");
        }
        Withdrawal byId = getById(opId);
        if (byId == null) {
            return Result.error("提现记录不存在，修改失败");
        }
        byId.setStatus(status);
        boolean b = updateById(byId);
        return b?Result.success():Result.error("修改审核状态失败");
    }

    @Override
    public Result queryList(WithdrawalDTO withdrawalDTO) {
        if(withdrawalDTO==null){
            throw new IllegalArgumentException("传参失败");
        }
        Integer pageIndex = withdrawalDTO.getPageIndex();
        Integer pageSize = withdrawalDTO.getPageSize();
        String name = withdrawalDTO.getOutUserName();
        if(pageIndex==0){
            pageIndex=1;
        }
        if(pageSize==0){
            pageSize=5;
        }
        if(name==null){
            throw new IllegalArgumentException("外部用户不存在，用户为空");
        }
        Page<WithdrawalVO> page =new Page<>(pageIndex,pageSize);
        List<WithdrawalVO> withdrawalVOS = withdrawalDao.queryList(name);
        Page<WithdrawalVO> withdrawalVOPage = page.setRecords(withdrawalVOS);
        return Result.success(withdrawalVOPage);

    }
}
