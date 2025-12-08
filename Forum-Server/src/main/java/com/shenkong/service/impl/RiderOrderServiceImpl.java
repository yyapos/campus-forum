package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderOrderDao;
import com.shenkong.entity.RiderOrder;
import com.shenkong.service.RiderOrderService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RiderOrderServiceImpl implements RiderOrderService {
    @Autowired
    private RiderOrderDao riderOrderDao;
    /**
     * 查询骑手订单
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<RiderOrder>> getAllRiderOrder(Integer pageNum, Integer pageSize) {
        IPage<RiderOrder> page = new Page<>(pageNum, pageSize);
        IPage<RiderOrder> resultPage = riderOrderDao.selectRiderOrderPage(page);
        return Result.success(resultPage);
    }
    /**
     * 根据条件查询骑手订单
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<RiderOrder>> getRiderOrderByCondition(
            String serviceName,
            String riderOrderNum,
            String riderName,
            String status,
            Integer pageNum,
            Integer pageSize) {

        IPage<RiderOrder> page = new Page<>(pageNum, pageSize);
        IPage<RiderOrder> resultPage = riderOrderDao.selectRiderOrderByCondition(page,serviceName,riderOrderNum,riderName,status);

        boolean hasCondition = (serviceName !=null && !serviceName.trim().isEmpty() || riderOrderNum !=null && !riderOrderNum.trim().isEmpty()
        || riderName != null && !riderName.trim().isEmpty() || status != null && !status.trim().isEmpty());
        if(hasCondition && resultPage.getTotal() == 0){
            return Result.error("暂无匹配的骑手订单");
        }else{
            return Result.success(resultPage);
        }
    }
}
