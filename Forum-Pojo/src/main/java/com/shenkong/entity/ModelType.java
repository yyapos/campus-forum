package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/11  15:15
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("t_modeltype")
public class ModelType {

    @TableId(value = "modelTypeId",type = IdType.AUTO)
    private Integer modelTypeId;

    @TableField(exist = false)
    private List<Integer> modelIds;

    private Integer goodsId; // 对应表中的goodsId字段（关联t_goods表）

    private String modelTypeName;

    private String delflag;

}

