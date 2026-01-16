package com.shenkong.vo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

/**
 * 支付订单返回结果（包含订单详情+微信支付调起参数）
 * 不修改原有VO，仅新增此类
 */
@Data
public class PayOrderResultVO {
    // 订单详情
    private OrderDetailVO orderDetail;
    // 微信支付调起参数（与前端对接的核心字段）
    private String appId;
    private String timeStamp;
    private String nonceStr;
    @JSONField(name = "package")
    private String packageStr; // 对应package（Java关键字，用packageStr替代）
    private String signType;
    private String paySign;
}