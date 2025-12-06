package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderDao;
import com.shenkong.entity.Rider;
import com.shenkong.entity.RiderOrder;
import com.shenkong.service.RiderService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Service
public class RiderServiceImpl implements RiderService {
    @Autowired
    private RiderDao riderDao;
    // 限定合法的审核状态值（避免传非法值）
    private static final List<String> VALID_STATUS = Arrays.asList("1", "2", "3");
    /**
     * 查询骑手列表
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<Rider>> getRiderWithBalancePage(Integer pageNum, Integer pageSize) {
        IPage<Rider> page = new Page<>(pageNum, pageSize);
        IPage<Rider> resultPage = riderDao.selectRiderWithBalance(page);
        return Result.success(resultPage);
    }
    /**
     * 根据手机号/姓名查询骑手列表
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<IPage<Rider>> getRiderWithBalanceByCondition(String riderName, String tel, Integer pageNum, Integer pageSize) {
        IPage<Rider> page = new Page<>(pageNum, pageSize);
        IPage<Rider> resultPage = riderDao.selectRiderWithBalanceByCondition(page, riderName, tel);
        boolean hasCondition = (riderName != null && !riderName.isEmpty())
                || (tel != null && !tel.isEmpty());
        if (hasCondition && resultPage.getRecords().isEmpty()) {
            return Result.error("暂无匹配的骑手信息");
        }
        return Result.success(resultPage);
    }
    /**
     * 根据手机号/姓名查询骑手列表
     * @param没有参数
     * @return返回成功或失败信息
     */
    @Override
    public Result<?> addRider(Rider rider) {
        if (!StringUtils.hasText(rider.getRiderName())) {
            return Result.error("骑手姓名不能为空");
        }
        if (!StringUtils.hasText(rider.getTel())) {
            return Result.error("联系方式不能为空");
        }
        if (rider.getTel().length() != 11) {
            return Result.error("手机号必须为11位");
        }
        if (!StringUtils.hasText(rider.getPwd())) {
            rider.setPwd("123456"); // 初始默认密码
        }
        if (!StringUtils.hasText(rider.getStatus())) {
            rider.setStatus("1");
        }
        if (!StringUtils.hasText(rider.getDelflag())) {
            rider.setDelflag("0");
        }
        int insertCount = riderDao.insertRider(rider);
        return insertCount > 0 ? Result.success("骑手新增成功") : Result.error("骑手新增失败");
    }

    //查询审核通过（status=2）的骑手
    @Override
    public Result<IPage<Rider>> getAuditPassedRiderPage(Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 10 : pageSize;

        IPage<Rider> page = new Page<>(pageNum, pageSize);
        IPage<Rider> resultPage = riderDao.selectAuditPassedRider(page);

        if (resultPage.getRecords().isEmpty()) {
            return Result.error("暂无审核通过的骑手");
        }
        return Result.success(resultPage);
    }

    //根据姓名/手机号查询审核通过（status=2）的骑手
    @Override
    public Result<IPage<Rider>> getAuditPassedRiderByCondition(String riderName, String tel, Integer pageNum, Integer pageSize) {
        pageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        pageSize = pageSize == null || pageSize < 1 || pageSize > 100 ? 10 : pageSize;
        String riderNameTrim = (riderName == null) ? null : riderName.trim();
        String telTrim = (tel == null) ? null : tel.trim();
        riderNameTrim = riderNameTrim == "" ? null : riderNameTrim;
        telTrim = telTrim == "" ? null : telTrim;
        IPage<Rider> page = new Page<>(pageNum, pageSize);
        IPage<Rider> resultPage = riderDao.selectAuditPassedRiderByCondition(page, riderNameTrim, telTrim);
        boolean hasCondition = (riderNameTrim != null) || (telTrim != null);
        if (resultPage.getRecords().isEmpty()) {
            if (hasCondition) {
                return Result.error("暂无匹配的审核通过骑手");
            } else {
                return Result.success(resultPage);
            }
        }
        return Result.success(resultPage);
    }
    //修改骑手审核状态
    @Override
    public Result<?> updateRiderStatus(Integer riderId, String status) {
        // 1. 参数非空校验
        if (riderId == null || riderId < 1) {
            return Result.error("骑手ID不能为空且必须为正整数");
        }
        if (!StringUtils.hasText(status)) {
            return Result.error("审核状态不能为空");
        }

        // 2. 状态值合法性校验
        if (!VALID_STATUS.contains(status)) {
            return Result.error("审核状态值非法，仅支持：1=待审核/2=审核通过/3=审核失败");
        }

        // 3. 执行更新
        int updateCount = riderDao.updateRiderStatus(riderId, status);

        // 4. 返回结果
        if (updateCount > 0) {
            String statusDesc = "1".equals(status) ? "待审核" : "2".equals(status) ? "审核通过" : "审核失败";
            return Result.success(statusDesc);
        } else {
            return Result.error("修改失败，骑手ID不存在或已删除");
        }
    }

    @Override
    public Double getPre(Integer id) {
        Double pre = this.riderDao.getPre(id);
        this.riderDao.updateStatusAndIsAccess(id);
        return pre;
    }

    @Override
    public Result<Integer> updateWithdraw(Double x) {
        this.riderDao.updateWithdraw(x);
        return null;
    }
}
