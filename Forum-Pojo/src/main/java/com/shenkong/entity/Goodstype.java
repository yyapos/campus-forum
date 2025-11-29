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
    private String delflag;
    /**
     * 是否通过(0否1是)
     */
    private String isAccess;
}