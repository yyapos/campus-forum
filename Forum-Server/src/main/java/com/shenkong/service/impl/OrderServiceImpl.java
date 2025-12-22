package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.OrderDao;
import com.shenkong.dto.OrderStatusDTO;
import com.shenkong.dto.ServiceOrderDTO;
import com.shenkong.entity.Order;
import com.shenkong.service.OrderService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {
    @Autowired
    private OrderDao orderDao;
    /**
     * 查询服务人员订单列表
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<Order>> getAllServiceStaffOrders(Integer pageNum, Integer pageSize) {
        IPage<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> resultPage = orderDao.selectAllServiceStaffOrders(page);
        return Result.success(resultPage);
    }
    /**
     * 根据条件查询服务人员订单列表
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<Order>> queryOrdersByFlexibleCondition(Integer pageNum, Integer pageSize, String orderInfo, String orderNum, String serviceStaffName, String orderStatus) {
        // 1. 分页参数校验
        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1 || pageSize > 100) pageSize = 10;

        // 2. 构造分页对象+查询数据
        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> resultPage = orderDao.selectOrdersByFlexibleCondition(
                page, orderInfo, orderNum, serviceStaffName, orderStatus
        );

        // 3. 关键判断：总条数为0 → 返回查不到提示
        if (resultPage.getTotal() == 0) {
            return Result.error("未查询到符合条件的订单");
        }

        // 4. 有数据 → 返回正常分页结果
        return Result.success(resultPage);
    }
    /**
     * 查询订单组状态列表
     * @param
     * @return返回成功或失败信息
     */
    @Override
    public Result<List<OrderStatusDTO>> getOrderGroupStatusList() {
        List<OrderStatusDTO> statusList = orderDao.selectOrderGroupStatusList();
        return Result.success(statusList);
    }

    /**
     * 根据orderId查询订单全部信息
     * @param
     * @return返回成功或失败信息
     */
    @Override
    public Result<Order> getOrderFullInfoById(Integer orderId) {
        // 1. 参数校验（orderId非空且为正整数）
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        // 2. 执行查询（关联所有表，返回完整信息）
        Order order = orderDao.selectOrderFullInfoById(orderId);

        // 3. 结果处理
        if (order != null) {
            return Result.success(order);
        } else {
            // 可能的原因：订单不存在、已删除、outUserId不是普通用户（被过滤）
            return Result.error("未查询到orderId=" + orderId + "的有效订单（订单可能已删除、不存在或关联用户角色不合理）");
        }
    }
    /**
     * 根据orderId删除订单
     * @param
     * @return返回成功或失败信息
     */
    @Override
    public Result<String> deleteOrderById(Integer orderId) {
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        //用LambdaUpdateWrapper构造更新条件
        int updateRows = orderDao.update(
                Wrappers.lambdaUpdate(Order.class)
                        .set(Order::getDelflag, "1")  // 设置delflag=1（逻辑删除）
                        .eq(Order::getOrderId, orderId)  // 精准匹配订单ID
                        .eq(Order::getDelflag, "0")  // 仅删除未被删除的订单
        );

        if (updateRows > 0) {
            return Result.success("订单删除成功");
        } else {
            return Result.error("订单删除失败（订单不存在或已被删除）");
        }
    }
    // 修改订单状态（仅更新orderStatus，无需名称）
//    @Override
//    public Result<String> updateOrderStatus(Integer orderId, String newOrderStatus) {
//        if (orderId == null || orderId < 1) {
//            return Result.error("订单ID不能为空且必须为正整数");
//        }
//        if (newOrderStatus == null || newOrderStatus.trim().isEmpty()) {
//            return Result.error("新订单状态（orderStatus，dkey）不能为空");
//        }
//
//        int updateRows = orderDao.update(
//                Wrappers.lambdaUpdate(Order.class)
//                        .set(Order::getOrderStatus, newOrderStatus)
//                        .eq(Order::getOrderId, orderId)
//                        .eq(Order::getDelflag, "0")
//        );
//
//        return updateRows > 0 ? Result.success("订单状态修改成功") : Result.error("订单状态修改失败（订单不存在或已删除）");
//    }
    /** 商家订单实现 **/
    @Override
    public Result<IPage<Order>> getMerchantOrders(Integer pageNum, Integer pageSize) {
        // 分页参数校验（与服务人员一致）
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 ? 10 : pageSize;

        IPage<Order> page = orderDao.selectMerchantOrders(new Page<>(pageNum, pageSize));
        return page.getTotal() > 0 ? Result.success(page) : Result.error("未查询到商家订单");
    }

    @Override
    public Result<IPage<Order>> queryMerchantOrdersByFlexibleCondition(Integer pageNum, Integer pageSize,
                                                                       String orderInfo, String orderNum,
                                                                       String merchantName, String orderStatus) {
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 10 : pageSize;

        Page<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> resultPage = orderDao.selectMerchantOrdersByFlexibleCondition(
                page, orderInfo, orderNum, merchantName, orderStatus
        );

        return resultPage.getTotal() > 0 ? Result.success(resultPage) : Result.error("未查询到符合条件的商家订单");
    }

    @Override
    public Result<Order> getMerchantOrderById(Integer orderId) {
        // 参数校验（与服务人员一致）
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        Order order = orderDao.selectMerchantOrderById(orderId);
        if (order != null) {
            return Result.success(order);
        } else {
            return Result.error("未查询到orderId=" + orderId + "的有效商家订单（订单可能已删除、不存在或关联商家/用户角色不合理）");
        }
    }





    /**
     * 获取所有待服务订单
     * @param currentSchoolId 当前服务人员选中的校区ID
     * @return
     */
    @Override
    public Result<List<ServiceOrderDTO>> getWaitingServiceOrders(Integer currentSchoolId) {
        // 1. 参数校验
        if (currentSchoolId == null) {
            return Result.error("校区ID不能为空");
        }

        // 2. 调用DAO查询原始数据 (不分页)
        List<ServiceOrderDTO> dtoList = orderDao.selectWaitingOrdersBySchoolId(currentSchoolId);

        // 3. 业务数据处理 (遍历列表进行格式化)
        if (dtoList != null && !dtoList.isEmpty()) {
            for (ServiceOrderDTO dto : dtoList) {
                // 处理订单类型文本
                if (dto.getOrderDetailsType() != null) {
                    // 假设 0:帮我送, 1:帮我取 (根据您之前截图推断)
                    // 如果逻辑相反，请在此处互换
                    if (dto.getOrderDetailsType() == 0) {
                        dto.setTypeText("帮我送");
                    } else if (dto.getOrderDetailsType() == 1) {
                        dto.setTypeText("帮我取");
                    }
                } else {
                    dto.setTypeText("未知类型");
                }

                // 处理体积字符串拼接 (格式: 长cm*宽cm*高cm)
                // 判空防止空指针
                BigDecimal len = dto.getDlength() != null ? dto.getDlength() : BigDecimal.ZERO;
                BigDecimal wid = dto.getWidth() != null ? dto.getWidth() : BigDecimal.ZERO;
                BigDecimal hei = dto.getHeight() != null ? dto.getHeight() : BigDecimal.ZERO;

                // 去除多余的0 (可选，如 10.00 -> 10)，这里直接拼接
                String volStr = len + "cm*" + wid + "cm*" + hei + "cm";
                dto.setVolumeString(volStr);
            }
        }

        // 4. 返回结果
        return Result.success(dtoList);
    }
    /**
     * 接单
     * @param orderId 订单ID
     * @param staffId 服务人员ID
     * @return
     */
    @Override
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public Result<String> acceptOrder(Integer orderId, Integer staffId) {
        if (orderId == null || staffId == null) {
            return Result.error("参数不完整");
        }

        // 执行 SQL 原子更新
        int rows = orderDao.acceptOrder(orderId, staffId);

        if (rows > 0) {
            return Result.success("接单成功");
        } else {
            return Result.error("接单失败：订单可能已被接走或您的账号权限不足");
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> finishOrder(Integer orderId, Integer staffId) {
        // 1. 基础参数校验
        if (orderId == null || staffId == null) {
            return Result.error("确认送达失败：订单ID或人员ID缺失");
        }

        // 2. 执行核心业务 SQL
        // 此处调用的是之前为您排版好的 completeOrderAndSettlement 方法
        int rows = orderDao.completeOrderAndSettlement(orderId, staffId);

        // 3. 结果判定
        if (rows > 0) {
            // 更新成功，说明该单确实属于该人员，且状态为 2
            return Result.success("订单已送达，服务收益已自动转入您的余额");
        } else {
            // 更新失败的原因可能包括：
            // - 订单状态已经不是 2 (可能已被其他管理员修改或已完成)
            // - 操作人 staffId 与订单绑定的 serviceStaffId 不一致（越权操作）
            // - 订单已被逻辑删除 (delflag = '1')
            return Result.error("确认送达失败：订单状态异常或您无权操作此订单");
        }
    }
}
