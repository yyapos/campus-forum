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

    private String dictionaryName;

    private String dictionaryTypeName;

    private String status;

    private Integer preId;

    private Integer pageNum;
    private Integer pageSize;


}
