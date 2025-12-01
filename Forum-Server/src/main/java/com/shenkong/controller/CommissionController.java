package com.shenkong.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.CommissionDTO;
import com.shenkong.entity.Commission;
import com.shenkong.service.CommissionService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/commission")
public class CommissionController {

    @Autowired
    private CommissionService commissionService;

    /**
     * 获取佣金列表
     * @param pageNum  页码
     * @param pageSize 页大小
     * @return 佣金列表
     */
    @RequestMapping("/getCommissionList")
    public Result<IPage<CommissionDTO>> getCommissionList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize
    ) {
        IPage<CommissionDTO> commissionPage = commissionService.getCommissionList(pageNum, pageSize);
        return Result.success(commissionPage);
    }

    /**
     * 删除服务佣金比例
     * @param commissionId 佣金id
     * @return 删除结果
     */
    @RequestMapping("/delCommission")
    public Result<Integer> delCommission(@RequestParam Integer commissionId) {
        return commissionService.delCommission(commissionId);
    }

    /**
     * 添加服务佣金比例
     * @param commission 佣金
     * @return 添加结果
     */
    @RequestMapping("/addCommission")
    public Result<Integer> addCommission(@RequestBody Commission commission) {
        return commissionService.addCommission(commission);
    }
    /**
     * 修改服务佣金比例
     * @param commission 佣金
     * @return 修改结果
     */
    @RequestMapping("/updateCommission")
    public Result<Integer> updateCommission(@RequestBody Commission commission) {
        return commissionService.updateCommission(commission);
    }

    /**
     * 获取所有上级服务
     * @return 上级服务列表
     */
    @RequestMapping("/getPreCommissionList")
    public Result<List<CommissionDTO>> getPreCommissionList() {
        return commissionService.getPreCommissionList();
    }

    /**
     * 查询合伙人分佣比例
     * @return 修改结果
     */
    @RequestMapping("/selectPartnerCommissionRate")
    public Result<BigDecimal> selectPartnerCommissionRate() {
        return commissionService.selectPartnerCommissionRate();
    }
    /**
     * 修改所有合伙人奋勇比例
     * @param commissionRate 合伙人分佣比例
     * @return 修改结果
     */
    @RequestMapping("/updateAllPartnerCommissionRate")
    public Result<Integer> updateAllPartnerCommissionRate(@RequestParam BigDecimal commissionRate) {
        return commissionService.updateAllPartnerCommissionRate(commissionRate);
    }
}
