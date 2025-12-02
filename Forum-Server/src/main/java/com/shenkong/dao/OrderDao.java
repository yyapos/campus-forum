package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.PartnerDTO;
import com.shenkong.entity.Order;
import com.shenkong.vo.OrderVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface OrderDao extends BaseMapper<Order> {
    //查询服务人员订单列表
    IPage<OrderVO> selectAllServiceStaffOrders(IPage<OrderVO> page);
    //根据条件查询服务人员订单列表
    IPage<OrderVO> queryServiceStaffOrdersByCondition(
            IPage<OrderVO> page,
            @Param("orderInformation") String orderInformation,
            @Param("orderNum") String orderNum,
            @Param("serviceStaffName") String serviceStaffName,
            @Param("orderStatus") String orderStatus
    );
    //查询订单组对应的所有状态信息（返回dkey和dictionaryName）
    List<Order> selectOrderGroupStatusList();
    //根据orderId查询订单全部信息
    Order selectOrderFullInfoByOrderId(@Param("orderId") Integer orderId);
}
