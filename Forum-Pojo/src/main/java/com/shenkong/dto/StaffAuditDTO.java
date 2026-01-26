package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

@Data
public class StaffAuditDTO {

    // 外部用户id
    private Integer outUserId;
    // 申请原因
    private String applyreason;
    // 服务所在区域
    private List<Integer> ids;


    @TableField(exist = false)
    private Integer currentSchoolId;


}
