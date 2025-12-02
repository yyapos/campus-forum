package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.OrderDao;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.entity.Order;
import com.shenkong.service.OrderService;
import com.shenkong.util.Result;
import com.shenkong.vo.OrderVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    public Result<IPage<OrderVO>> getAllServiceStaffOrders(Integer pageNum, Integer pageSize) {
        IPage<OrderVO> page = new Page<>(pageNum, pageSize);
        IPage<OrderVO> resultPage = orderDao.selectAllServiceStaffOrders(page);
        return Result.success(resultPage);
    }
    /**
     * 根据条件查询服务人员订单列表
     * @param pageNum 第几页 pageSize 每页显示几条
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<OrderVO>> queryServiceStaffOrdersByCondition(Integer pageNum, Integer pageSize,
                                                                     String orderInformation, String orderNum,
                                                                     String serviceStaffName, String orderStatus) {
        // 1. 分页参数校验
        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1 || pageSize > 100) pageSize = 10;

        // 2. 构造分页对象+查询数据
        Page<OrderVO> page = new Page<>(pageNum, pageSize);
        IPage<OrderVO> resultPage = orderDao.queryServiceStaffOrdersByCondition(
                page, orderInformation, orderNum, serviceStaffName, orderStatus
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
    public Result<List<Order>> getOrderGroupStatusList() {
        List<Order> statusList = orderDao.selectOrderGroupStatusList();
        return Result.success(statusList);
    }

    /**
     * 根据orderId查询订单全部信息
     * @param
     * @return返回成功或失败信息
     */
    @Override
    public Result<Order> getOrderFullInfoByOrderId(Integer orderId) {
        // 1. 参数校验（orderId不能为空）
        if (orderId == null || orderId < 1) {
            return Result.error("订单ID不能为空且必须为正整数");
        }

        // 2. 调用Dao层查询
        Order order = orderDao.selectOrderFullInfoByOrderId(orderId);

        // 3. 结果处理（无数据返回提示）
        if (order == null) {
            return Result.error("未查询到orderId=" + orderId + "的有效订单（订单可能已删除或不存在）");
        }

        return Result.success(order);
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
}
