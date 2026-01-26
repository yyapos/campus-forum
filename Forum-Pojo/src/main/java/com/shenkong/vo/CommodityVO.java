package com.shenkong.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author 写你的名字
 * @Date 2026/1/5 下午4:16 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Data
public class CommodityVO {
    private Integer merchantId;
    private String merchantName;
    private Integer commodityId;
    private String commodityName;
    private BigDecimal price;
    private String goodsPicture;
    private BigDecimal minorderamount;
    private BigDecimal deliveryFee;
}
