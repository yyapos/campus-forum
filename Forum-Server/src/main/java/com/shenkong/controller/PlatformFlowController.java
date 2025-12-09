package com.shenkong.controller;

import com.shenkong.service.PlatformFlowService;
import com.shenkong.util.Result;
import com.shenkong.vo.MonthlyFlowVO;
import com.shenkong.vo.PlatformFlowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;


@RestController
@RequestMapping("/platformflow")
public class PlatformFlowController {

    @Autowired
    private PlatformFlowService platformFlowService;

    @RequestMapping("/daily")
    public Result<PlatformFlowVO> getTotalPaymentAmountDaily() {

        LocalDate nowDate = LocalDate.now();
        String date = nowDate.toString();

        PlatformFlowVO vo = new PlatformFlowVO();
        vo.setTotalPaymentAmountDaily(platformFlowService.getTotalPaymentAmountDaily(date));
        vo.setWithdrawalAmountDaily(platformFlowService.getWithdrawalAmountDaily(date));
        vo.setTotalFlowAmountDaily(platformFlowService.getTotalFlowAmountDaily(date));
        vo.setDealAmountDaily(platformFlowService.getDealAmountDaily(date));
        vo.setServiceIncomeDaily(platformFlowService.getServiceIncomeDaily(date));
        vo.setOrderCountDaily(platformFlowService.getOrderCountDaily(date));
        return Result.success(vo);
    }

    /**
     * 查询当年每个月的总流水
     * 示例：/platformflow/monthly?year=2025 (若不传year，默认查询当年)
     */
    @RequestMapping("/monthly")
    public Result<List<MonthlyFlowVO>> getPlatformFlowMonthly() {

        LocalDate nowDate = LocalDate.now();
        String queryYear = nowDate.getYear() + "";

        List<MonthlyFlowVO> monthlyFlowList = platformFlowService.getMonthlyTotalFlow(queryYear);

        return Result.success(monthlyFlowList);
    }


}
