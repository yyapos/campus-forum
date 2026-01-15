package com.shenkong.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * @Author 写你的名字
 * @Date 2025/12/19 下午3:01 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class AddrVO {
    @TableId(value="outUserAddressId",type = IdType.AUTO)
    private Integer outUserAddressId;
    private Integer outUserId;
    private String contactName;
    private String contactTel;

    /**
     * 地址
     */
    private String contactAddress;

    /**
     * 门牌号（新增字段）
     */
    private String doorNumber;
}
