package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Rider {
    //骑手Id
    private Integer riderId;
    //骑手姓名
    private String riderName;
    //联系方式
    private String tel;
    //密码
    private String pwd;
    //性别
    private String sex;
    //住址
    private String address;
    //紧急联系人
    private String emergencyContact;
    //骑手昵称
    private String nickName;
    //骑手头像访问路径
    private String riderAvatar;
    //身份证号
    private String idCard;
    //审核状态
    private String status;
    //是否删除
    private String delflag;
    // 余额
    private BigDecimal withdrawal;
    // 提现余额
    private BigDecimal applyMoney;
    //审核状态名称
    @TableField(exist = false)
    private String statusName;
    //备注
    private String remark;
}
