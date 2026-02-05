package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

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

    @TableField(exist = false)
    private Integer merchantId;

    /**
     * 商品主图
     */
    private String goodsPicture;

    @TableField(exist = false)
    private MultipartFile img;

    /**
     * 单价
     */
    private BigDecimal price;

    private Integer getMoneyType;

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

    private BigDecimal rate;

    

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

    private Integer sort;

    @TableField(exist = false)
    private String typeName;



    private Integer modelId;

    @TableField(exist = false)
    private Integer[] modellists;


    @TableField(exist = false)
    private List<Integer> modelTypeList;

    @TableField(exist = false)
    private String mainImage;    // 主图路径（查询时组装）
    @TableField(exist = false)
    private List<String> detailImages;
    // ========== 新增：接收图片路径的字段（非数据库字段）==========
    @TableField(exist = false) // 关键：标记为非数据库字段，避免MyBatisPlus操作时报错
    private String mainImageUrl; // 主图路径（前端传）
    @TableField(exist = false)
    private List<String> detailImageUrls;

}