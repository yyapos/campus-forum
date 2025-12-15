package com.shenkong.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 订单详情查询返回VO
 */
@Data
public class OrderDetailVO {
    // 基础字段
    private String pickName;            // 取件人姓名
    private String pickAddress;         // 取件地址
    private String pickTel;             // 取件人电话
    private String receiveName;         // 收件人姓名
    private String receiveAddress;      // 收件地址
    private String receiveTel;          // 收件人电话
    private String serviceName;         // 订单服务名称
    private String serviceStaffName;    // 服务人员姓名
    private String serviceStaffTel;     // 服务人员电话
    private String orderNum;            // 订单编号
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime orderTime;    // 原始订单时间
    private String orderTimeStr;        // 格式化订单时间（yyyy-MM-dd HH:mm:ss）
    private String payWay;              // 支付方式
    private BigDecimal paymentAmount;   // 付款金额
    private String orderStatus;         // 订单状态（用于判断是否返回sendTime）
    private String orderStatusName;     // 订单状态名称（关联t_dictionary）
    private String sendTime;            // 配送时间（orderStatus=1/2时返回，格式HH:mm-HH:mm）

    // 格式化订单时间（LocalDateTime → yyyy-MM-dd HH:mm:ss）
    public void setOrderTimeStr(LocalDateTime orderTime) {
        if (orderTime == null) {
            this.orderTimeStr = null;
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        this.orderTimeStr = orderTime.format(formatter);
    }

    // 生成sendTime（orderStatus=1/2时调用）
    public void generateSendTime(LocalDateTime orderTime) {
        if ((orderStatus.equals("1") || orderStatus.equals("2")) && orderTime != null) {
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            String startTime = orderTime.format(timeFormatter);
            String endTime = orderTime.plusMinutes(30).format(timeFormatter); // 订单时间+30分钟
            this.sendTime = startTime + "-" + endTime;
        }
    }
}