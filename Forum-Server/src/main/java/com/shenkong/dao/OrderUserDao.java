package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.entity.Order;
import com.shenkong.entity.OrderUserAddress;
import com.shenkong.vo.OrderDetailVO;
import com.shenkong.vo.OrderListByOutUserIdVO;
import com.shenkong.vo.OrderStaffVO;
import com.shenkong.vo.ServiceNameVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderUserDao {
    /**
     * 校验用户ID是否存在
     */
    Integer checkOutUserIdExists(@Param("outUserId") Integer outUserId);

    /**
     * 查询用户默认地址
     */
    List<OrderUserDTO> selectDefaultAddressByOutUserId(@Param("outUserId") Integer outUserId);

    /**
     * 分页查询用户地址
     */
    IPage<OrderUserDTO> selectAddressByOutUserIdWithPage(IPage<OrderUserDTO> page, @Param("outUserId") Integer outUserId);

    /**
     * 插入用户地址（新增/存入地址簿）
     */
    void insertOutUserAddress(Map<String, Object> paramMap);
    /**
     * 校验地址ID是否存在
     */
    Integer selectCountByAddressId(@Param("outUserAddressId") Integer outUserAddressId);

    /**
     * 根据地址ID查询对应的用户ID（outUserId）
     */
    Integer selectOutUserIdByAddressId(@Param("outUserAddressId") Integer outUserAddressId);

    /**
     * 修改地址
     */
    Integer updateAddress(Map<String, Object> paramMap);
    /**
     * 根据地址ID查询原始地址详情（含所有字段）
     */
    OrderUserAddress selectAddressDetailById(@Param("outUserAddressId") Integer outUserAddressId);
    /**
     * 逻辑删除地址（更新delflag='1'）
     */
    Integer deleteAddressById(@Param("outUserAddressId") Integer outUserAddressId);

    //插入订单（t_order）
    void insertOrder(Order order);

    //插入订单详情
    void insertOrderDetails(Map<String, Object> paramMap);

    //查询分佣比例（根据分佣名称）
    BigDecimal selectCommissionRateByName(@Param("commissionName") String commissionName);

    //查询合伙人费率
    BigDecimal selectPartnerRate();
    /**
     * 分页查询用户的全部服务人员订单
     */
    IPage<OrderStaffVO> selectStaffOrderByOutUserId(
            IPage<OrderStaffVO> page,
            @Param("outUserId") Integer outUserId
    );
    /**
     * 根据orderId查询订单详情
     */
    OrderDetailVO selectOrderDetailByOrderId(@Param("orderId") Integer orderId);
    /**
     * 更新订单状态：1→3（支付订单）
     */
    int updateOrderStatusTo3(@Param("orderId") Integer orderId);

    /**
     * 根据orderId查询订单详情
     */
    OrderDetailVO selectOrderDetailWithStatusName(@Param("orderId") Integer orderId);
    /**
     * 查询待支付的订单列表
     */
    IPage<OrderListByOutUserIdVO> selectOrderListByOutUserIdAndStatus1(
            IPage<OrderListByOutUserIdVO> page,
            @Param("outUserId") Integer outUserId
    );
    /**
     * 查询待收货的订单列表
     */
    IPage<OrderListByOutUserIdVO> selectOrderListByOutUserIdAndStatus2(
            IPage<OrderListByOutUserIdVO> page,
            @Param("outUserId") Integer outUserId
    );
    /**
     * 查询已完成的订单列表
     */
    IPage<OrderListByOutUserIdVO> selectOrderListByOutUserIdAndStatus4(
            IPage<OrderListByOutUserIdVO> page,
            @Param("outUserId") Integer outUserId
    );
    //根据outUserId查询schoolId
    Integer selectSchoolIdByOutUserId(@Param("outUserId") Integer outUserId);

    //根据schoolId查询校区名称/范围
    Map<String, String> selectSchoolInfoBySchoolId(@Param("schoolId") Integer schoolId);
    /**
     * 根据订单ID查询所属用户ID
     */
    Integer selectOutUserIdByOrderId(@Param("orderId") Integer orderId);
    /**
     * 查询所有有效校区（delflag=0）
     */
    @Select("SELECT schoolId, province, city, address FROM t_school WHERE delflag = '0'")
    List<Map<String, Object>> selectAllValidSchool();
    //根据outUserId和orderId查询订单
    OrderDetailVO selectOrderByOutUserIdAndOrderId(Integer outUserId, Integer orderId);

    //更新订单状态
    int updateOrderStatus(Integer orderId, String orderStatus, String orderStatusName);
    //根据serviceName查询t_services的serviceId
    Integer selectServiceIdByServiceName(@Param("serviceName") String serviceName);
    //插入订单详情
    void insertOrderDetailsWithoutOrderId(Map<String, Object> paramMap);

    //根据sendOrderDetailsId查询订单详情
    Map<String, Object> selectOrderDetailsBySendId(@Param("sendOrderDetailsId") Integer sendOrderDetailsId);

    //更新订单详情的oredrId
    int updateOrderDetailsOrderId(@Param("sendOrderDetailsId") Integer sendOrderDetailsId, @Param("orderId") Integer orderId);
    //根据serviceId查询是否允许线下交易
    Integer selectIsOfflineTransactionByServiceId(@Param("serviceId") Integer serviceId);
    //线下支付更新订单表：利润置0 + 状态从1改4
    int updateOrderForOfflinePay(@Param("orderId") Integer orderId);

    //线下支付更新订单详情表：支付方式改为线下支付
    int updateOrderDetailsPayWayForOfflinePay(@Param("orderId") Integer orderId);

    //校验订单状态是否为1（待付款）
    Integer checkOrderStatusIs1(@Param("orderId") Integer orderId);
    //校验订单是否可删除
    Integer checkOrderCanDelete(@Param("orderId") Integer orderId);

    //逻辑删除订单
    int deleteOrderById(@Param("orderId") Integer orderId);

    //逻辑删除订单详情
    int deleteOrderDetailsByOrderId(@Param("orderId") Integer orderId);
    /**
     * 分页查询所有有效服务名称
     */
    IPage<ServiceNameVO> selectServiceNameWithPage(IPage<ServiceNameVO> page);
}