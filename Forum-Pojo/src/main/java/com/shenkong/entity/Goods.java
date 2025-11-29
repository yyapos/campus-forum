package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 
 * @TableName t_goods
 */
@TableName(value ="t_goods")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Goods {
    /**
     * 商品Id
     */
    @TableId(value="goodsId",type = IdType.AUTO)
    private Integer goodsId;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 商品主图
     */
    private String goodsPicture;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 服务商家收益
     */
    private BigDecimal merchantEarning;

    /**
     * 合伙人收益
     */
    private BigDecimal partnerEarning;

    /**
     * 上下架状态
     */
    private String shelfStatus;

    /**
     * 审核状态
     */
    private String status;

    /**
     * 型号
     */
    private String model;

    /**
     * 卖点
     */
    private String sellingPoint;

    /**
     * 商品分类Id
     */
    private Integer goodsTypeId;

    /**
     * 图文详情
     */
    private String graphicDetails;

    /**
     * 是否删除(0否1是)
     */
    private String delflag;
    /**
     * 是否通过(0否1是)
     */
    private String isAccess;
}