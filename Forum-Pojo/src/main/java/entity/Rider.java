package entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 
 * @TableName t_rider
 */
@TableName(value ="t_rider")
@Data
public class Rider {
    /**
     * 骑手Id
     */
    @TableId(type = IdType.AUTO)
    private Integer riderId;

    /**
     * 骑手姓名
     */
    private String riderName;

    /**
     * 联系方式
     */
    private String tel;

    /**
     * 密码
     */
    private String pwd;

    /**
     * 性别
     */
    private String sex;

    /**
     * 住址
     */
    private String address;

    /**
     * 紧急联系人
     */
    private String emergencyContact;

    /**
     * 审核状态
     */
    private String status;

    /**
     * 是否删除
     */
    private String delflag;
}