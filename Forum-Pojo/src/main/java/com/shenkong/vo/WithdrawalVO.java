package com.shenkong.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午5:58 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class WithdrawalVO {

    @TableId
    private Integer opId;
    private String OutUserName;

    private BigDecimal totalMoney;
    private String schoolName;
    private BigDecimal applyMoney;
    private String platform;
    private String status;
}
