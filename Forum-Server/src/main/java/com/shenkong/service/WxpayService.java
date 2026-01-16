package com.shenkong.service;

import com.shenkong.util.Result;
import com.wechat.pay.java.service.payments.jsapi.model.PrepayWithRequestPaymentResponse;

import java.util.Map;

public interface WxpayService {

    /**
     * 获取微信支付下单参数 (JSAPI签名)
     * 修改点：入参由 orderId 改为 payBatchNum，支持合并支付
     * * @param payBatchNum 支付批次号 (对应数据库 payBatchNum 字段)
     * @return 包含 appId、paySign 等前端调起支付的核心参数
     */
    Result<PrepayWithRequestPaymentResponse> getPayInfo2(String payBatchNum);

    /**
     * 处理微信支付 V3 异步回调通知 (支付结果处理)
     * 内部逻辑已重构为根据回调中的 out_trade_no (即 payBatchNum) 批量更新订单状态
     * * @param notifyData 微信发送的加密通知报文
     * @return 返回给微信的应答报文 (SUCCESS/FAIL)
     */
    String handleGoodsPayNotify(String notifyData);
}