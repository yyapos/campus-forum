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
    // ========== 2. 新增配送费规则（独立） ==========
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> addRiderRule(TRiderRule riderRule) {
        // 新增禁止传ruleId
        if (riderRule.getRuleId() != null) {
            return Result.error("新增规则禁止传入ruleId，请移除该字段");
        }

        // 基础校验（和原逻辑一致）
        String ruleType = riderRule.getRuleType();
        if (ruleType == null || !VALID_RULE_TYPES.contains(ruleType)) {
            return Result.error("规则类型非法，仅支持：distance（按距离）、time（按时间）");
        }
        String isDefault = riderRule.getIsDefault();
        if (isDefault == null || !VALID_IS_DEFAULT.contains(isDefault)) {
            return Result.error("是否生效标识非法，仅支持：0（否）、1（是）");
        }

        // 按规则类型校验必传字段
        if ("distance".equals(ruleType)) {
            BigDecimal perKmFee = riderRule.getPerKmFee();
            if (perKmFee == null || perKmFee.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("按距离规则时，每公里价格（perKmFee）不能为空且必须大于0");
            }
        } else if ("time".equals(ruleType)) {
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

        // 执行新增
        Integer addResult = riderRuleDao.addRiderRule(riderRule);
        if (addResult == null || addResult == 0) {
            return Result.error("新增配送费规则失败");
        }
        return Result.success("新增配送费规则成功");
    }

    // ========== 3. 修改配送费规则（独立） ==========
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> updateRiderRule(TRiderRule riderRule) {
        // 修改强制传ruleId
        Integer ruleId = riderRule.getRuleId();
        if (ruleId == null || ruleId < 1) {
            return Result.error("修改规则必须传入合法的ruleId（正整数）");
        }

        // 查询旧规则（不存在则报错）
        TRiderRule oldRule = riderRuleDao.selectRiderRuleById(ruleId);
        if (oldRule == null) {
            return Result.error("修改失败：该ruleId不存在");
        }

        // 合并字段：仅用传入的非空字段覆盖旧值，未传入的保留原值
        String newRuleType = riderRule.getRuleType() == null ? oldRule.getRuleType() : riderRule.getRuleType();
        String newIsDefault = riderRule.getIsDefault() == null ? oldRule.getIsDefault() : riderRule.getIsDefault();
        BigDecimal newPerKmFee = riderRule.getPerKmFee() == null ? oldRule.getPerKmFee() : riderRule.getPerKmFee();
        BigDecimal newDayFee = riderRule.getDayFee() == null ? oldRule.getDayFee() : riderRule.getDayFee();
        BigDecimal newNightFee = riderRule.getNightFee() == null ? oldRule.getNightFee() : riderRule.getNightFee();
        String newDayStart = riderRule.getDayStart() == null ? oldRule.getDayStart() : riderRule.getDayStart();
        String newDayEnd = riderRule.getDayEnd() == null ? oldRule.getDayEnd() : riderRule.getDayEnd();

        // 覆盖合并后的值到入参对象
        riderRule.setRuleType(newRuleType);
        riderRule.setIsDefault(newIsDefault);
        riderRule.setPerKmFee(newPerKmFee);
        riderRule.setDayFee(newDayFee);
        riderRule.setNightFee(newNightFee);
        riderRule.setDayStart(newDayStart);
        riderRule.setDayEnd(newDayEnd);

        // 基础校验（和原逻辑一致）
        if (!VALID_RULE_TYPES.contains(newRuleType)) {
            return Result.error("规则类型非法，仅支持：distance（按距离）、time（按时间）");
        }
        if (!VALID_IS_DEFAULT.contains(newIsDefault)) {
            return Result.error("是否生效标识非法，仅支持：0（否）、1（是）");
        }

        // 按规则类型校验必传字段（合并后的值）
        if ("distance".equals(newRuleType)) {
            if (newPerKmFee == null || newPerKmFee.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("按距离规则时，每公里价格（perKmFee）不能为空且必须大于0");
            }
        } else if ("time".equals(newRuleType)) {
            if (newDayFee == null || newDayFee.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("按时间规则时，白天配送费（dayFee）不能为空且必须大于0");
            }
            if (newNightFee == null || newNightFee.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("按时间规则时，夜间配送费（nightFee）不能为空且必须大于0");
            }
            if (newDayStart == null || !newDayStart.matches(TIME_PATTERN)) {
                return Result.error("按时间规则时，白天开始时段（dayStart）格式非法，需为HH:mm（如08:00）");
            }
            if (newDayEnd == null || !newDayEnd.matches(TIME_PATTERN)) {
                return Result.error("按时间规则时，白天结束时段（dayEnd）格式非法，需为HH:mm（如18:00）");
            }
        }

        // 执行更新（动态SQL，仅更新非空字段）
        Integer updateResult = riderRuleDao.updateRiderRule(riderRule);
        if (updateResult == null || updateResult == 0) {
            return Result.error("修改配送费规则失败");
        }
        return Result.success("修改配送费规则成功");
    }
}
