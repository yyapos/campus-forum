package com.shenkong.service;

import com.shenkong.util.Result;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;

import java.util.Map;

public interface PayService {


    Result<PrepayWithRequestPaymentResponse> getPayInfo2(Integer userId);
}
