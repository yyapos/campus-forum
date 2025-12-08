package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dao.RiderRuleDao;
import com.shenkong.entity.TRiderRule;
import com.shenkong.service.RiderRuleService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Service
public class RiderRuleServiceImpl implements RiderRuleService {
    @Autowired
    private RiderRuleDao riderRuleDao;

    // 合法的规则类型
    private static final List<String> VALID_RULE_TYPES = Arrays.asList("distance", "time");
    // 合法的“是否生效”标识
    private static final List<String> VALID_IS_DEFAULT = Arrays.asList("0", "1");
    // 时段格式校验（HH:mm，如08:00）
    private static final String TIME_PATTERN = "^([01]\\d|2[0-3]):[0-5]\\d$";
    //查询配送费设置
    @Override
    public Result<IPage<TRiderRule>> getRiderRuleByPage(Integer pageNum, Integer pageSize) {
        Page<TRiderRule> page = new Page<>(pageNum, pageSize);
        IPage<TRiderRule> rulePage = riderRuleDao.selectRiderRuleByPage(page);

        if (rulePage.getRecords().isEmpty()) {
            return Result.error("暂无已设置的配送费规则");
        }
        return Result.success(rulePage);
    }
    //配送费规则设置
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> setRiderRule(TRiderRule riderRule) {
        String ruleType = riderRule.getRuleType();
        if (ruleType == null || !VALID_RULE_TYPES.contains(ruleType)) {
            return Result.error("规则类型非法，仅支持：distance（按距离）、time（按时间）");
        }

        String isDefault = riderRule.getIsDefault();
        if (isDefault == null || !VALID_IS_DEFAULT.contains(isDefault)) {
            return Result.error("是否生效标识非法，仅支持：0（否）、1（是）");
        }

        if ("distance".equals(ruleType)) {
            // 按距离：每公里价格必须非空且大于0
            BigDecimal perKmFee = riderRule.getPerKmFee();
            if (perKmFee == null || perKmFee.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("按距离规则时，每公里价格（perKmFee）不能为空且必须大于0");
            }
        } else if ("time".equals(ruleType)) {
            // 按时间：白天/夜间费用、时段必须非空且合法
            BigDecimal dayFee = riderRule.getDayFee();
            BigDecimal nightFee = riderRule.getNightFee();
            String dayStart = riderRule.getDayStart();
            String dayEnd = riderRule.getDayEnd();

            if (dayFee == null || dayFee.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("按时间规则时，白天配送费（dayFee）不能为空且必须大于0");
            }
            if (nightFee == null || nightFee.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("按时间规则时，夜间配送费（nightFee）不能为空且必须大于0");
            }
            if (dayStart == null || !dayStart.matches(TIME_PATTERN)) {
                return Result.error("按时间规则时，白天开始时段（dayStart）格式非法，需为HH:mm（如08:00）");
            }
            if (dayEnd == null || !dayEnd.matches(TIME_PATTERN)) {
                return Result.error("按时间规则时，白天结束时段（dayEnd）格式非法，需为HH:mm（如18:00）");
            }
        }

        Integer optResult;
        if (riderRule.getRuleId() == null) {
            // 无ruleId → 新增规则
            optResult = riderRuleDao.addRiderRule(riderRule);
        } else {
            // 有ruleId → 更新现有规则
            optResult = riderRuleDao.updateRiderRule(riderRule);
        }

        if (optResult == null || optResult == 0) {
            return Result.error("配送费规则设置失败，请检查参数");
        }

        String optDesc = riderRule.getRuleId() == null ? "新增" : "更新";
        return Result.success(optDesc + "配送费规则成功");
    }
}
