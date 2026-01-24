package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 
 * @TableName t_partner
 */
@TableName(value ="t_partner")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Partner {
    /**
     * 合伙人Id
     */
    @TableId(value="partnerId",type = IdType.AUTO)
    private Integer partnerId;

    /**
     * 合伙人姓名
     */
    private String partnerName;

    /**
     * 上一级Id
     */
    private Integer preId;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 推广码
     */
    private String referralCode;

    /**
     * 是否删除
     */
    private String delflag;

    /**
     * 打款账户
     */
    private String paymentAccount;

    /**
     * 审核状态
     */
    private String status;
    /**
     * 是否有上一级
     */
    private String isPre;
    //接收前端传入的多个校区ID
    @TableField(exist = false)
    private List<Integer> schoolIds;
    //返回给前端的校区名称
    @TableField(exist = false)
    private String schoolNames;
    //合伙人头像
    private String partnerAvatar;
    //备注
    private String remark;
    //删除审核记录
    private String isDelete;
    private String pwd;
    private LocalDateTime applyTime;
}