package com.shenkong.controller;

import com.shenkong.service.PayService;
import com.shenkong.service.WxpayService;
import com.shenkong.util.Result;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RequestMapping("/wx")
@RestController
public class WxpayController {

    @Autowired
    private WxpayService wxpayService;

    /**
     * 发起支付请求
     * 逻辑：根据支付批次号获取该批次下所有订单的总额，并获取微信 JSAPI 调起支付所需的所有签名参数。
     * @param payBatchNum 支付批次号 (对应数据库中的 payBatchNum 字段)
     */
    @RequestMapping(value="/pay")
    public Result<PrepayWithRequestPaymentResponse> pay(@RequestParam String payBatchNum){
        // 调用 PayService 层获取基于批次号的预支付签名参数
        return this.wxpayService.getPayInfo2(payBatchNum);
    }

    /**
     * 微信支付异步回调通知
     * 功能：接收微信支付结果通知，解密并验证后，根据批次号将关联的所有订单状态修改为待接单 (3)。
     * 注意：此 URL 需与微信商户平台配置的 notify_url 一致。
     * @param notifyData 微信发送的加密通知报文
     * @return 返回给微信的应答报文 (SUCCESS/FAIL)
     */
    @PostMapping("/notify")
    public String handlePayNotify(@RequestBody String notifyData) {
        // 调用 PayService 中重构后的批量解密及状态更新逻辑
        return wxpayService.handleGoodsPayNotify(notifyData);
    }
}