package com.shenkong.vo;

import lombok.Data;
import java.util.List;

@Data
public class OrderStaffPageVO {
    // 第一组：帮我送订单列表
    private List<OrderStaffVO> sendOrderList;
    // 第二组：帮我取订单列表
    private List<OrderStaffVO> pickOrderList;
    // 第三组：分页参数（按要求放在列表后）
    private Long total;    // 总订单数
    private Long current;  // 当前页
    private Long pages;    // 总页数
    private Long size;     // 每页条数
}