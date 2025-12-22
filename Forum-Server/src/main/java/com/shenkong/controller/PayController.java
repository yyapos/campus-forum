package com.shenkong.controller;

import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
@RequestMapping("/shenkong")
@RestController
public class PayController {
     @Autowired
     private PayService payService;

    @RequestMapping(value="/pay")
    public Result<PrepayWithRequestPaymentResponse> pay(Integer userId){
        return this.payService.getPayInfo2(userId);
    }
}
