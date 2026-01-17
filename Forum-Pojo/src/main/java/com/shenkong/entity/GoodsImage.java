package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 商品图片关联实体（和帖子图片实体结构一致）
 */
@Data
@TableName("t_goods_image")
public class GoodsImage {
    @TableId(type = IdType.AUTO)
    private Integer id;          // 主键ID

    private Integer goodsId;     // 关联商品ID
    private String imageUrl;     // 图片路径（uploadAvatar返回）
    private String imageType;    // main/detail
    private Integer sort;        // 排序号

    private String delflag;      // 是否删除 0-否 1-是

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime; // 创建时间
}