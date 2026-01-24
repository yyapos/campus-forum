package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 服务人员订单查询返回VO
 */
@Data
public class OrderStaffVO {
    private Integer orderId;            // 订单ID
    private String pickName;            // 取件人姓名
    private String pickAddress;         // 取件地址
    private String pickTel;             // 取件人电话
    private String receiveName;         // 收件人姓名
    private String receiveAddress;      // 收件地址
    private String receiveTel;          // 收件人电话
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime orderTime;    // 原始订单时间
    private String orderTimeStr;        // 格式化订单时间（含时分秒：yyyy年M月d日 HH:mm:ss）
    private Integer orderDetailsType;   // 订单类型（0/1）
    private String orderDetailsTypeDesc;// 订单类型描述（帮我送/帮我取）
    private String orderStatus;         // 订单状态
    private String orderStatusName;     // 订单状态名称（关联t_dictionary获取）
    private Integer serviceId;
//    private String sendTime;            // 配送时间（orderStatus=2时返回：HH:mm-HH:mm）

    // 格式化订单时间（含时分秒）
    public void setOrderTimeStr() {
        if (this.orderTime == null) {
            this.orderTimeStr = null;
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年M月d日 HH:mm");
        this.orderTimeStr = this.orderTime.format(formatter);
    }

    // 设置订单类型描述
    public void setOrderDetailsTypeDesc() {
        if (this.orderDetailsType == 0) {
            this.orderDetailsTypeDesc = "帮我送";
        } else if (this.orderDetailsType == 1) {
            this.orderDetailsTypeDesc = "帮我取";
        } else {
            this.orderDetailsTypeDesc = "未知类型";
        }
    }

//    // 生成sendTime（orderStatus=2时调用）
//    public void generateSendTime() {
//        if ("2".equals(this.orderStatus) && this.orderTime != null) {
//            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
//            String startTime = this.orderTime.format(timeFormatter);
//            String endTime = this.orderTime.plusMinutes(30).format(timeFormatter);
//            this.sendTime = startTime + "-" + endTime;
//        }
//    }
}