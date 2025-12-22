package com.shenkong.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.shenkong.service.PayService;
import com.shenkong.util.Result;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.jsapi.JsapiService;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class PayServiceImpl implements PayService {
    @Value("${wechat.appid}")
    private String appid;
    @Value("${wechat.mchId}")
    private String mchid;
    @Value("${wechat.serialNo}")
    private String serialNo;
    @Value("${wechat.key}")
    private String key;





    @Override
    public Result<PrepayWithRequestPaymentResponse> getPayInfo2(Integer userId) {
        System.out.println("开始支付.....");
        String openid = "oOYcH7TG7AJmFWCpLYAiDYnAPzXU";
        //TODO 创建订单 生成out_trade_no  goods+6位随机数+时间戳+userId
        String out_trade_no = "goods"+ RandomUtil.randomNumbers(6)+System.currentTimeMillis()+1;
        try{
            Config config = new RSAAutoCertificateConfig.Builder()
                    .merchantId(mchid)
                    .privateKeyFromPath("D:\\202507\\10.SpringBoot\\Spring-weChatGrantLogin\\src\\main\\resources\\apiclient_key.pem")
                    .merchantSerialNumber(serialNo)
                    .apiV3Key(key)
                    .build();
            JsapiService jsapiService = new JsapiService.Builder()
                    .config(config)
                    .build();

            PrepayRequest request = new PrepayRequest();
            request.setAppid(appid);
            request.setMchid(mchid);
            request.setDescription("想吃外卖");
            request.setOutTradeNo(out_trade_no);
            request.setTimeExpire("2023-03-01T16:04:05+08:00");
            request.setNotifyUrl("https://oa.baoerkeji.com.cn/school/api/notifyurl");
            Amount amount = new Amount();
            amount.setTotal(1000);
            request.setAmount(amount);
            Payer payer = new Payer();
            payer.setOpenid(openid);
            request.setPayer(payer);

            PrepayResponse prepay = jsapiService.prepay(request);
            // 5. 获取前端调起支付的参数（SDK已封装签名逻辑）
            JsapiServiceExtension jsapiServiceExtension = new JsapiServiceExtension.Builder().config(config).build();
            PrepayWithRequestPaymentResponse response = jsapiServiceExtension.prepayWithRequestPayment(request);

            System.out.println("前端调起支付参数：");
            System.out.println("appId: " + response.getAppId());
            System.out.println("timeStamp: " + response.getTimeStamp());
            System.out.println("nonceStr: " + response.getNonceStr());
            System.out.println("package: prepay_id=" + prepay.getPrepayId());
            System.out.println("signType: RSA");
            System.out.println("paySign: " + response.getPaySign());
            return Result.success(response);
        }catch(Exception ex){
            ex.printStackTrace();
            return Result.error("支付失败");
        }

    }
}
