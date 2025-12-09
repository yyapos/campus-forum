package com.shenkong.dto;

import lombok.Data;

/**
 * @Author 写你的名字
 * @Date 2025/12/9 上午9:54 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class WithdrawalDTO {
    private Integer pageIndex;
    private Integer pageSize;
    private String outUserName;

}
