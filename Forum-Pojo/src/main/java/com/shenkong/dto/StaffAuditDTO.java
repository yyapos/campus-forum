package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.util.List;

@Data
public class StaffAuditDTO {

    // 外部用户id
    private Integer outUserId;
    // 外部用户姓名
    private String outUserName;
    // 联系方式
    private String tel;
    // 服务所在区域
    private List<Integer> ids;


}
