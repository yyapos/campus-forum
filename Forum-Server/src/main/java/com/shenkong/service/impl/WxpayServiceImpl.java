package com.shenkong.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shenkong.dao.ShopCarAndGoodsDao;
import com.shenkong.entity.Order;
import com.shenkong.service.PayService;
import com.shenkong.service.WxpayService;
import com.shenkong.util.Result;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import com.wechat.pay.java.service.payments.jsapi.JsapiServiceExtension;
import com.wechat.pay.java.service.payments.jsapi.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;

@Service
public class WxpayServiceImpl implements WxpayService {
    private static final Logger logger = LoggerFactory.getLogger(WxpayServiceImpl.class);

    @Value("${wechat.appid}") private String appid;
    @Value("${wechat.mchId}") private String mchid;
    @Value("${wechat.serialNo}") private String serialNo;
    @Value("${wechat.key}") private String apiV3Key; // API V3密钥
    @Value("${wechat.privateKeyPath}") private String privateKeyPath;
    @Value("${wechat.notifyUrl}") private String notifyUrl;

    @Autowired
    private ShopCarAndGoodsDao shopCarAndGoodsDao;

    /**
     * 获取合并支付参数
     * @param payBatchNum 支付批次号
     */
    @Override
    public Result<PrepayWithRequestPaymentResponse> getPayInfo2(String payBatchNum) {
        // 1. 根据支付批次号查询该批次下的所有子订单
        List<Order> orders = shopCarAndGoodsDao.selectOrdersByBatchNum(payBatchNum);
        if (orders == null || orders.isEmpty()) {
            return Result.error("支付单据不存在");
        }

        // 2. 校验状态并累加计算总支付金额
        BigDecimal totalPaymentAmount = BigDecimal.ZERO;
        Integer outUserId = null;
        String merchantNames = ""; // 用于支付描述展示

        for (Order order : orders) {
            // 校验订单状态是否为待付款 (1)
            if (!"1".equals(order.getOrderStatus())) {
                return Result.error("订单[" + order.getOrderNum() + "]状态异常，无法支付");
            }
            totalPaymentAmount = totalPaymentAmount.add(order.getPaymentAmount());
            outUserId = order.getOutUserId();
            merchantNames = order.getMerchantName();
        }

        // 3. 获取用户 OpenID
        String openid = shopCarAndGoodsDao.selectOpenidByOutUserId(outUserId);
        if (openid == null || openid.isEmpty()) {
            return Result.error("未获取到用户支付凭证(OpenID)");
        }

        try {
            // 4. 微信支付配置初始化
            org.springframework.core.io.ClassPathResource resource = new org.springframework.core.io.ClassPathResource(privateKeyPath);
            String privateKeyString;
            try (java.io.InputStream inputStream = resource.getInputStream()) {
                privateKeyString = org.springframework.util.StreamUtils.copyToString(inputStream, java.nio.charset.StandardCharsets.UTF_8);
            }
            Config config = new RSAAutoCertificateConfig.Builder()
                    .merchantId(mchid)
                    .privateKey(privateKeyString)
                    .merchantSerialNumber(serialNo)
                    .apiV3Key(apiV3Key)
                    .build();

            // 5. 构造预下单请求
            PrepayRequest request = new PrepayRequest();
            request.setAppid(appid);
            request.setMchid(mchid);
            request.setDescription("支付订单");

            // 支付批次号 payBatchNum
            request.setOutTradeNo(payBatchNum);

            // 将毫秒转成秒（截断毫秒部分），确保符合 RFC3339 格式
            // truncatedTo(ChronoUnit.SECONDS) 会直接去掉秒之后的所有小数位
            String timeExpire = ZonedDateTime.now()
                    .plusMinutes(15)
                    .truncatedTo(ChronoUnit.SECONDS)
                    .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            request.setTimeExpire(timeExpire);

            request.setNotifyUrl(notifyUrl);

            // 设置总金额（单位：分）
            Amount amount = new Amount();
            int totalFee = totalPaymentAmount.multiply(new BigDecimal("100")).setScale(0, RoundingMode.HALF_UP).intValue();
            amount.setTotal(totalFee);
            request.setAmount(amount);

            Payer payer = new Payer();
            payer.setOpenid(openid);
            request.setPayer(payer);

            // 6. 调用 SDK 发起下单
            JsapiServiceExtension service = new JsapiServiceExtension.Builder().config(config).build();
            PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(request);

            return Result.success(response);
        } catch (Exception ex) {
            logger.error("合并支付下单异常, 批次号: {}", payBatchNum, ex);
            return Result.error("支付下单失败");
        }
    }

    /**
     * 处理微信支付异步回调
     * 逻辑：
     * 1. 根据 merchantId 判断订单类型
     * 2. 外卖订单 (merchantId != null): 状态 1 -> 3
     * 3. 服务订单 (merchantId == null): 状态 1 -> 4，并累加服务人员收益到其余额
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleGoodsPayNotify(String notifyData) {
        try {
            // 1. 解密回调数据
            String plainText = decryptV3NotifyDataByJDK(notifyData);
            JSONObject notifyJson = JSON.parseObject(plainText);

            if (!"SUCCESS".equals(notifyJson.getString("trade_state"))) {
                return "FAIL";
            }

            String payBatchNum = notifyJson.getString("out_trade_no");

            // 2. 获取该批次下的所有子订单
            List<Order> orders = shopCarAndGoodsDao.selectOrdersByBatchNum(payBatchNum);
            if (orders == null || orders.isEmpty()) {
                logger.error("回调处理失败：未找到批次号 {} 对应的订单", payBatchNum);
                return "FAIL";
            }

            // 3. 判断类型（以第一条订单为准）
            Order sample = orders.get(0);
            // 核心判断：merchantId 为空是服务订单，否则是外卖订单
            boolean isServiceOrder = (sample.getMerchantId() == null || sample.getMerchantId() == 0);
            String targetStatus = isServiceOrder ? "4" : "3";

            // 4. 解析金额（用于 SQL 校验，防止金额篡改）
            JSONObject amountJson = notifyJson.getJSONObject("amount");
            BigDecimal totalPayAmount = new BigDecimal(amountJson.getString("total"))
                    .divide(new BigDecimal(100), 2, RoundingMode.HALF_UP);

            // 5. 修改订单状态
            int rows = shopCarAndGoodsDao.updateStatusByBatchNum(payBatchNum, totalPayAmount, targetStatus);

            // 6. 只有是【服务订单】且【状态修改成功】时，才处理余额累加
            if (rows > 0 && isServiceOrder) {
                for (Order order : orders) {
                    // 安全校验：确保服务人员 ID 和 收益都不为空才执行加钱操作
                    if (order.getServiceStaffId() != null && order.getServiceProfit() != null) {
                        // 调用 DAO 更新 t_outuser 表的 totalMoney 字段
                        shopCarAndGoodsDao.addStaffBalance(order.getServiceStaffId(), order.getServiceProfit());
                    }
                }
                logger.info("服务订单处理完成：状态更新为4，且已累加服务人员收益。批次号: {}", payBatchNum);
            } else if (rows > 0) {
                logger.info("外卖订单处理完成：状态更新为3。批次号: {}", payBatchNum);
            }

            return rows > 0 ? "SUCCESS" : "FAIL";
        } catch (Exception e) {
            logger.error("处理合并支付回调异常", e);
            return "FAIL";
        }
    }

    /**
     * 微信支付 V3 标准 AES-GCM 解密
     */
    private String decryptV3NotifyDataByJDK(String notifyData) throws Exception {
        JSONObject map = JSON.parseObject(notifyData);
        JSONObject resource = map.getJSONObject("resource");

        String ciphertext = resource.getString("ciphertext");
        String nonce = resource.getString("nonce");
        String ad = resource.getString("associated_data");

        byte[] keyBytes = apiV3Key.getBytes(StandardCharsets.UTF_8);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        SecretKeySpec spec = new SecretKeySpec(keyBytes, "AES");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(128, nonce.getBytes(StandardCharsets.UTF_8));

        cipher.init(Cipher.DECRYPT_MODE, spec, gcmSpec);
        cipher.updateAAD(ad.getBytes(StandardCharsets.UTF_8));

        return new String(cipher.doFinal(Base64.getDecoder().decode(ciphertext)), StandardCharsets.UTF_8);
    }
}