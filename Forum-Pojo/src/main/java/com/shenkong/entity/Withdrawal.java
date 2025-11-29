package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_withdrawal
 */
@TableName(value ="t_withdrawal")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Withdrawal {
    /**
     * 提现Id
     */
    @TableId(value="withdrawalId",type = IdType.AUTO)
    private Integer withdrawalId;

    /**
     * 用户Id
     */
    private Integer userId;

    /**
     * 审核状态
     */
    private String status;
    /**
     * 是否通过(0否1是)
     */
    private String isAccess;
}