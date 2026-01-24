package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 
 * @TableName t_goodstype
 */
@TableName(value ="t_goodstype")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Goodstype {
    /**
     * 商品分类Id
     */
    @TableId(value="goodsTypeId",type = IdType.AUTO)
    private Integer goodsTypeId;

    /**
     * 分类名称
     */
    private String goodsTypeName;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     */
    private String status;

    /**
     * 上一级
     */
    private Integer preId;

    /**
     * 是否删除(0否1是)
     */
    @TableLogic
    private String delflag;

    /**
     * 商家ID：0为系统默认，非0为商家私有
     */
    private Integer merchantId;

}