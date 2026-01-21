package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author 写你的名字
 * @Date 2026/1/21 下午3:08 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("t_partnernotice")
public class PNotice {
    private Integer PnoticeId;
    private String PnoticeTitle;
    private String PnoticeContent;
    private String PpublishTime;
    private String delflag;
}
