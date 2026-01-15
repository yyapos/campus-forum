package com.shenkong.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
public class RiderNoticeDTO {
    // 通知ID
    private Integer noticeId;
    // 通知类型
    private Integer noticeType;
    // 通知类型名称
    private String noticeTypeName;
    // 通知标题
    private String title;
    // 通知内容
    private String content;
    // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    //删除
    private String delflag;
}