package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Author 写你的名字
 * @Date 2026/1/6 上午11:26 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
@TableName(value ="t_merchant")
public class MLDTD {
    private String tel;
    private String pwd;
    @TableField(exist = false)
    private String lpwd;
}
