package com.shenkong.controller;

import com.shenkong.service.PlatformFlowService;
import com.shenkong.util.Result;
import com.shenkong.vo.PlatformFlowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Date;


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
        vo.setTotalFlowAmountDaily(vo.getTotalPaymentAmountDaily().add(vo.getWithdrawalAmountDaily()));
        return Result.success(vo);
    }



}
