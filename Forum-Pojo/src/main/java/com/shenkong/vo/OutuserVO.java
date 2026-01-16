package com.shenkong.vo;

import lombok.Data;

/**
 * 外部用户多表查询VO（仅接收多表联查结果，不关联数据库表）
 */
@Data
public class OutuserVO {
    private Integer outUserId;
    private String outUserName;
    private String tel;
    private String sex;
    private Integer totalMoney;
    private String schoolName;
    private String outUserTypeName;
}