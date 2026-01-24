package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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
    // 申请原因
    private String applyreason;

    // 审核状态（1未审核，2审核通过，3审核不通过）
    private String status;
    // 删除标志（0否1是）
    private String delflag;
    // 申请校区
    private Integer schoolId;


    @TableField(exist = false)
    private List<String> schoolName;
    @TableField(exist = false)
    private String outUserName;


}
