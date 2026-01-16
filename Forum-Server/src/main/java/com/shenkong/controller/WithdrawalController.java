package com.shenkong.controller;

import com.shenkong.dto.WithdrawalDTO;
import com.shenkong.entity.Withdrawal;
import com.shenkong.service.WithdrawalService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午5:49 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/withdrawal")
public class WithdrawalController {
    @Autowired
    private WithdrawalService withdrawalService;
    @GetMapping("/list")
    public Result withdrawalList(@RequestParam(value = "pageIndex") Integer pageIndex,
                                 @RequestParam(value="pageSize") Integer pageSize){
        return withdrawalService.withdrawalList(pageIndex,pageSize);
    }
    @PutMapping("/update")
    public Result updateWithdrawal(@RequestBody Withdrawal withdrawal){
        return withdrawalService.updateWithdrawal(withdrawal);
    }
    @PostMapping("/query")
    public Result queryList(@RequestBody WithdrawalDTO withdrawalDTO){
        return withdrawalService.queryList(withdrawalDTO);
    }
}
