package com.shenkong.entity;


import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.BigInteger;

@TableName(value ="t_shopcar")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopCar {

    // 购物车Id
    @TableId(value="shopcarId",type = IdType.AUTO)
    private BigInteger shopcarId;
    // 外部用户id
    private Integer outUserId;
    // 上级购物车id，即用户主购物车id
    private BigInteger preId;
    // 商家id
    private Integer merchantId;
    // 商品总金额
    private BigDecimal goodstotal;
    // 是否达到最小起送金额
    private String isreachminorder;

}
