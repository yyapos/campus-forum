package com.shenkong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/11  15:02
 * @Version: 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("t_model")
public class Model {
    @TableId(value="modelId",type = IdType.AUTO)
    private Integer modelId;

    private String modelName;

    private BigDecimal modelPrice;

    private String modelPicture;

    private String status;

    private String delflag;
}
