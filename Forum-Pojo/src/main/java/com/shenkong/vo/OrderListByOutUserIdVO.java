package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
public class OrderListByOutUserIdVO {
    private Integer orderId;            // 订单ID
    private String pickName;            // 取件人姓名
    private String pickAddress;         // 取件地址
    private String pickTel;             // 取件人电话
    private String receiveName;         // 收件人姓名
    private String receiveAddress;      // 收件地址
    private String receiveTel;          // 收件人电话
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime orderTime;    // 原始订单时间
    private String orderTimeStr;
    private Integer orderDetailsType;   // 订单类型（0帮我送1帮我取）
    private String orderDetailsTypeDesc;// 订单类型描述
    private String orderStatus;         // 订单状态（固定为1）
    private String orderStatusName;     // 订单状态名称
    private String serviceId;           //服务类型id
//    private String sendTime;            // 配送时间（HH:mm-HH:mm）
//    private String distance;            // 骑行距离（格式：XXX米）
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
        this.orderDetailsTypeDesc = this.orderDetailsType == 0 ? "帮我送" : "帮我取";
    }

    // 生成sendTime
//    public void generateDefaultSendTime() {
//        if (this.orderTime != null) {
//            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
//            String startTime = this.orderTime.format(timeFormatter);
//            String endTime = this.orderTime.plusMinutes(30).format(timeFormatter);
//            this.sendTime = startTime + "-" + endTime;
//        }
//    }
}