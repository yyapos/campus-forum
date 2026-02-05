// 新增 GoodsModel 实体类
package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@Data
@TableName("t_goods_model")
public class GoodsModel {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer goodsId;
    private Integer modelId;
    private String delflag = "0";
}

