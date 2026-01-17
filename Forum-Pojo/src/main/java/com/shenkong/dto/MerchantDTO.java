package com.shenkong.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Data
public class MerchantDTO {
    // 商家Id
    private Integer merchantId;
    // 商家名称
    private String merchantName;
    // 联系方式
    private String tel;
    // 所在区域
    private String area;
    // 所属合伙人
    private Integer partnerId;
    // 打款账户
    private String paymentAccount;
    // 地址
    private String address;
    // 邮箱
    private String email;
    // 密码
    private String pwd;
    // 最小订单金额
    private BigDecimal minorderamount;
    // 营业开始时间
    private LocalTime opentime;
    // 营业结束时间
    private LocalTime closetime;
    // 商家logo
    private String logo;

    // 审核状态(1未审核，2审核通过，3审核不通过)
    private String status;
    // 是否删除(0否1是)商家列表
    private String delflag;
    // 是否删除（0否1是）审核记录
    private String del;

    // 省
    private String province;
    // 市
    private String city;
    // 区
    private String district;

    // 所属合伙人名称
    private String partnerName;
    // 审核状态的中文名称
    private String statusName;

    // 商家余额
    private BigDecimal totalincome;
    //  营业执照图片(多张用逗号隔开)
    private String licenseimgs;
    // 失败原因
     private String note;
    // 经营范围
    private String businessscope;
     // 是否营业(0否1是)
    private String isopen;
    // 经营范围
    private List<String> businessScopeList;
}
