package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.PartnerCountDao;
import com.shenkong.dto.PartnerCountDTO;
import com.shenkong.dto.PartnerCountSchoolDTO;
import com.shenkong.dto.PartnerSchoolDTO;
import com.shenkong.dto.SevenDayProfitDTO;
import com.shenkong.util.Result;
import com.shenkong.service.PartnerCountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PartnerCountServiceImpl implements PartnerCountService {

    @Autowired
    private PartnerCountDao partnerCountDao;


    @Override
    public Result<?> getSchoolOrderCountByPartnerId(
            Integer partnerId,
            Integer pageNum,
            Integer pageSize) {

        try {
            // 验证参数
            Assert.notNull(partnerId, "合伙人ID不能为空");
            Assert.isTrue(partnerId > 0, "合伙人ID必须大于0");

            // 设置默认值
            if (pageNum == null || pageNum <= 0) {
                pageNum = 1;
            }
            if (pageSize == null || pageSize <= 0) {
                pageSize = 10;
            } else if (pageSize > 100) {
                pageSize = 100;
            }

            // 创建分页对象并查询
            Page<PartnerCountDTO> page = new Page<>(pageNum, pageSize);
            IPage<PartnerCountDTO> result = partnerCountDao.selectSchoolOrderCountByPartnerId(page, partnerId);

            // 添加并列排名（核心修改）
            List<PartnerCountDTO> records = result.getRecords();
            if (records != null && !records.isEmpty()) {
                int currentRank = 1; // 当前排名
                int currentOrderCount = records.get(0).getOrderCount(); // 上一个订单数
                int sameCount = 1; // 相同订单数的校区数量

                // 第一个校区先初始化排名
                records.get(0).setRank(currentRank);

                // 从第二个校区开始遍历
                for (int i = 1; i < records.size(); i++) {
                    PartnerCountDTO current = records.get(i);
                    if (current.getOrderCount() == currentOrderCount) {
                        // 订单数相同，并列排名
                        current.setRank(currentRank);
                        sameCount++;
                    } else {
                        // 订单数不同，更新排名
                        currentRank += sameCount;
                        current.setRank(currentRank);
                        // 重置相同数量和当前订单数
                        currentOrderCount = current.getOrderCount();
                        sameCount = 1;
                    }
                }
            }

            // 返回Result包装的结果
            return Result.success(result);

        } catch (IllegalArgumentException e) {
            return Result.error("参数错误：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    //查询今日和七日的数据
    @Override
    public Result<?> getSchoolPartnerStats(Integer schoolId) {

        try {
            // 验证参数
            Assert.notNull(schoolId, "校区ID不能为空");
            Assert.isTrue(schoolId > 0, "校区ID必须大于0");

            // 查询今日数据
            PartnerCountSchoolDTO todayStats = partnerCountDao.selectSchoolPartnerStatsBySchoolId(schoolId);

            // 如果查询结果为空，直接返回空结果
            if (todayStats == null) {
                return Result.success(null);
            }

            // 查询过去7天平均数据
            PartnerCountSchoolDTO sevenDayStats = partnerCountDao.selectSevenDayAvgStatsBySchoolId(schoolId);

            if (sevenDayStats != null) {
                // 将7天平均值设置到返回对象中
                todayStats.setAvgSevenDayProfit(sevenDayStats.getAvgSevenDayProfit());
                todayStats.setAvgSevenDayOrderCount(sevenDayStats.getAvgSevenDayOrderCount());
            } else {
                // 如果没有过去7天的数据，设置为0
                todayStats.setAvgSevenDayProfit(BigDecimal.ZERO);
                todayStats.setAvgSevenDayOrderCount(BigDecimal.ZERO);
            }

            return Result.success(todayStats);

        } catch (IllegalArgumentException e) {
            return Result.error("参数错误：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("查询失败：" + e.getMessage());
        }
    }
    //查询七天的收益
    @Override
    public Result<?> getSchoolSevenDayProfit(Integer schoolId) {
        try {
            // 验证参数
            Assert.notNull(schoolId, "校区ID不能为空");
            Assert.isTrue(schoolId > 0, "校区ID必须大于0");

            // 调用DAO查询7天每日收益
            List<SevenDayProfitDTO> sevenDayProfitList = partnerCountDao.selectSchoolSevenDayProfitBySchoolId(schoolId);

            return Result.success(sevenDayProfitList);
        } catch (IllegalArgumentException e) {
            return Result.error("参数错误：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("查询7天收益失败：" + e.getMessage());
        }
    }
    //查询校区
    @Override
    public Result<?> getSchoolListByPartnerId(Integer partnerId) {
        try {
            // 参数校验
            Assert.notNull(partnerId, "合伙人ID不能为空");
            Assert.isTrue(partnerId > 0, "合伙人ID必须为正整数");

            // 查询关联的有效校区
            List<PartnerSchoolDTO> schoolList = partnerCountDao.selectSchoolListByPartnerId(partnerId);

            return Result.success(schoolList);
        } catch (IllegalArgumentException e) {
            return Result.error("参数错误：" + e.getMessage());
        } catch (Exception e) {
            return Result.error("查询校区列表失败：" + e.getMessage());
        }
    }
}