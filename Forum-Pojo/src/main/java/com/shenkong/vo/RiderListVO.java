package com.shenkong.vo;

import lombok.Data;

/**
 * 骑手列表查询
 */
@Data
public class RiderListVO {
    private Integer riderId;          // 骑手ID
    private String riderName;         // 骑手姓名
    private String tel;               // 手机号
    private String idCard;            // 身份证号
    private String idCardFrontUrl;    // 身份证正面图片
    private String idCardBackUrl;     // 身份证反面图片
    private String statusName;        // 审核状态名称
    private String remark;            //备注
}