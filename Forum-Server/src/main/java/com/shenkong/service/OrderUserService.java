package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shenkong.dto.OrderUserDTO;
import com.shenkong.util.Result;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

public interface OrderUserService {
    /**
     * 查询用户默认地址
     */
    Result<Object> getDefaultAddressByOutUserId(Integer outUserId);

    /**
     * 分页查询用户地址
     */
    Result<IPage<OrderUserDTO>> getAddressByOutUserIdWithPage(Integer outUserId, Integer pageNum, Integer pageSize);

    /**
     * 处理发货信息
     */
    Result<OrderUserDTO> handleDeliveryInfo(Map<String, Object> paramMap);
    /**
     * 编辑地址接口
     * @param paramMap 请求参数：outUserAddressId（必填）、contactAddress/doorNumber/contactName/contactTel（可选）、isSave（必填）、pageNum/pageSize（分页）
     * @return 该用户的地址分页列表
     */
    Result<IPage<OrderUserDTO>> editAddress(Map<String, Object> paramMap);
    /**
     * 逻辑删除地址
     * @param paramMap 请求参数：outUserAddressId（必填）
     * @return 删除结果
     */
    Result<Object> deleteAddress(@RequestBody Map<String, Object> paramMap);
}