package com.shenkong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.WithdrawalDTO;
import com.shenkong.entity.Withdrawal;
import com.shenkong.util.Result;
import com.shenkong.vo.PageResult;
import com.shenkong.vo.WithdrawalVO;
import org.springframework.stereotype.Service;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午5:52 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
public interface WithdrawalService extends IService<Withdrawal> {
    Result<PageResult<WithdrawalVO>> withdrawalList(Integer pageIndex, Integer pageSize);

    Result updateWithdrawal(Withdrawal withdrawal);

    Result<PageResult<WithdrawalVO>> queryList(WithdrawalDTO withdrawalDTO);
}
