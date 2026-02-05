package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 
 * @TableName t_merchant
 */
@TableName(value ="t_merchant")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Merchant {
    /**
     * 商家Id
     */
    @TableId(value="merchantId",type = IdType.AUTO)
    private Integer merchantId;

    /**
     * 商家名称
     */
    private String merchantName;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 所在区域
     */
    private String area;

    /**
     * 所属合伙人
     */
    private Integer partnerId;

    /**
     * 打款账户
     */
    private String paymentAccount;

    /**
     * 地址
     */
    private String address;

    /**
     * 邮箱
     */
    private String email;
    /**
     * 密码
     */
    private String pwd;

    /**
     * 最小订单金额
     */
    private BigDecimal minorderamount;
    /**
     * 营业开始时间
     */
    private LocalTime opentime;
    /**
     * 营业结束时间
     */
    private LocalTime closetime;

    /**
     * 商家logo
     */
    private String logo;


    /**
     * 审核状态(1未审核，2审核通过，3审核不通过)
     */
    private String status;

    /**
     * 是否删除(0否1是) 商家列表
     */
    private String delflag;
    /**
     * 是否删除（0否1是）审核记录
     */
    private String del;


    //审核失败备注
    private String note;

    // 商家余额
    private BigDecimal totalincome;
    // 相关资质 (多张图用逗号隔开)
    private String licenseimgs;
    // 经营范围
    private String businessscope;
    // 是否在营业
    private String isopen;
    // 注册时间
    private LocalDateTime createTime;

    @TableField(exist = false)
    private List<String> businessScopeList; // 用于接收前端传来的数组

    // 经营的范围id（商品类型id）
    private String businessScopeIds;
}