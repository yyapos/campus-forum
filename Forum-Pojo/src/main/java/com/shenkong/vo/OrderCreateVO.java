package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
public class OrderCreateVO {
    private Integer orderId;            // 订单ID
    private Integer outUserId;          // 用户ID
    private String pickName;            // 取件人姓名
    private String pickAddress;         // 取件地址
    private String pickTel;             // 取件人电话
    private String receiveName;         // 收件人姓名
    private String receiveAddress;      // 收件地址
    private String receiveTel;          // 收件人电话
    private String serviceName;         // 订单类型
    private String serviceStaffName;    // 服务人员姓名（默认null）
    private String serviceStaffTel;     // 服务人员电话（默认null）
    private String orderNum;            // 订单编号
    private String payBatchNum;         // 支付批次号
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime orderTime;    // 下单时间
    private String payWay;              // 支付方式（固定：在线支付）
    private BigDecimal paymentAmount;   // 付款金额
    private String detailinfo;          //订单详细信息
//    private String sendTime;            // 配送时间（如：20:30-21:00）
//    private String distance;            // 骑行距离（格式：XXX米）

//    // 自动生成sendTime（下单时间半小时后）
//    public void generateDefaultSendTime(LocalDateTime orderTime) {
//        if (orderTime == null) {
//            this.sendTime = null;
//            return;
//        }
//        // 格式化时间部分（HH:mm）
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
//        String startTime = orderTime.format(formatter);
//        String endTime = orderTime.plusMinutes(30).format(formatter);
//        this.sendTime = startTime + "-" + endTime;
//    }
}