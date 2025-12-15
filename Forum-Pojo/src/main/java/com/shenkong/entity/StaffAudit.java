package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@TableName(value ="t_staffaudit")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffAudit {
    // 服务人员审核id
    @TableId(value="staffauditId",type = IdType.AUTO)
    private Integer staffauditId;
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
    // 审核状态（0否1是）
    private String status;

    private String createTime;

    private String delflag;

    @TableField(exist = false)
    private String merchantName;
}
