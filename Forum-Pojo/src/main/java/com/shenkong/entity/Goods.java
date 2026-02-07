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
import java.util.Map;

/**
 * 商品实体类（适配t_goods表，不开启驼峰命名，兼容JSON参数接收）
 * @TableName t_goods
 */
@TableName(value = "t_goods") // 明确指定表名，与数据库一致
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Goods {
    /**
     * 商品Id（主键，自增）
     */
    @TableId(value = "goodsId", type = IdType.AUTO) // 字段名与数据库一致，无需驼峰
    private Integer goodsId;

    /**
     * 商品名称
     */
    private String goodsName; // 数据库字段goodsName，无需驼峰，匹配

    /**
     * 商家ID（非数据库字段，前端传参/业务逻辑用）
     */
    @TableField(exist = false) // 关键：标记为非数据库字段，避免MyBatis-Plus操作表时报错
    private Integer merchantId;

    /**
     * 商品主图（数据库字段：goodsPicture）
     */
    private String goodsPicture; // 与数据库字段名完全一致

    /**
     * 上传的主图文件（非数据库字段，仅用于图片上传接口）
     */
    @TableField(exist = false)
    private MultipartFile img;

    /**
     * 单价（数据库字段：price）
     */
    private BigDecimal price; // 与数据库字段名一致

    /**
     * 收款类型（数据库字段：getMoneyType）
     */
    private Integer getMoneyType; // 与数据库字段名一致

    /**
     * 服务商家收益（数据库字段：merchantEarning）
     */
    private BigDecimal merchantEarning; // 与数据库字段名一致

    /**
     * 合伙人收益（数据库字段：partnerEarning）
     */
    private BigDecimal partnerEarning; // 与数据库字段名一致

    /**
     * 上下架状态（数据库字段：shelfStatus）
     */
    private String shelfStatus; // 与数据库字段名一致

    /**
     * 审核状态（数据库字段：status）
     */
    private String status; // 与数据库字段名一致

    /**
     * 型号标识（数据库字段：model）
     */
    private String model; // 与数据库字段名一致

    /**
     * 费率（数据库字段：rate）
     */
    private BigDecimal rate; // 与数据库字段名一致

    /**
     * 卖点（数据库字段：sellingPoint）
     */
    private String sellingPoint; // 与数据库字段名一致

    /**
     * 商品分类Id（数据库字段：goodsTypeId）
     */
    private Integer goodsTypeId; // 与数据库字段名一致

    /**
     * 图文详情（数据库字段：graphicDetails）
     */
    private String graphicDetails; // 与数据库字段名一致

    /**
     * 是否删除(0否1是)（数据库字段：delflag）
     */
    private String delflag; // 与数据库字段名一致

    /**
     * 排序（数据库字段：sort）
     */
    private Integer sort; // 与数据库字段名一致

    /**
     * 分类名称（非数据库字段，查询时组装）
     */
    @TableField(exist = false)
    private String typeName;

    /**
     * 型号ID（数据库字段：modelId）
     */
    private Integer modelId; // 与数据库字段名一致

    /**
     * 型号列表（非数据库字段，前端传参用）
     */
    @TableField(exist = false)
    private Integer[] modellists;

    /**
     * 型号类型列表（非数据库字段，查询时组装）
     */
    @TableField(exist = false)
    private List<Integer> modelTypeList;

    /**
     * 主图路径（非数据库字段，查询时组装）
     */
    @TableField(exist = false)
    private String mainImage;

    /**
     * 详情图列表（非数据库字段，查询时组装）
     */
    @TableField(exist = false)
    private List<String> detailImages;

    /**
     * 主图路径（非数据库字段，前端上传后传参用）
     */
    @TableField(exist = false)
    private String mainImageUrl;

    /**
     * 详情图URL列表（非数据库字段，前端传参用）
     */
    @TableField(exist = false)
    private List<String> detailImageUrls;

    /**
     * 型号类型+型号数据（非数据库字段，适配你指定的JSON参数格式）
     */
    @TableField(exist = false)
    private Map<String, Map<String, Map<String, Object>>> modelTypes;


    @TableField(exist = false)
    private Map<String, Map<String, Object>> modelTypesList;




    // ========== 新增：补充型号ID列表（非数据库字段，查询商品时返回关联的型号ID） ==========
    @TableField(exist = false)
    private List<Integer> modelIds;

    @TableField(exist = false)
    private List<Model> modelList;
}