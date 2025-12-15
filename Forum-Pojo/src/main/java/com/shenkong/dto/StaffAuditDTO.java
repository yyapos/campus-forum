package com.shenkong.dto;

import lombok.Data;

@Data
public class StaffAuditDTO {

    // 外部用户id
    private Integer outUserId;
    // 外部用户姓名
    private String outUserName;
    // 联系方式
    private String tel;
    // 服务所在区域
    private String area;
    // 服务商家id
    private Integer merchantId;
    // 打款账户
    private String paymentAccount;



//    // 省
//    private String province;
//    // 市
//    private String city;
//    // 区
//    private String district;
}
