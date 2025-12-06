package com.shenkong.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @Author: shenkong_wang
 * @Description: TODO
 * @Date: 2025/12/1  14:34
 * @Version: 1.0
 */
@Data
public class DictionaryDTO {
    /**
     * 字典名称
     */
    private String dictionaryName;

    private String dictionaryTypeName;

    /**
     * 备注
     */
    private String remarks;

    /**
     * 状态
     */
    private String status;

    /**
     * 上一级
     */
    private Integer dictionaryTypeId;

    private Integer dkey;

    /**
     *
     */

}
