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

    //查询配送费设置
    @Override
    public Result<IPage<TRiderRule>> getRiderRuleByPage(Integer pageNum, Integer pageSize) {
        // 分页参数默认值
        pageNum = (pageNum == null || pageNum < 1) ? 1 : pageNum;
        pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

        Page<TRiderRule> page = new Page<>(pageNum, pageSize);
        IPage<TRiderRule> rulePage = riderRuleDao.selectRiderRuleByPage(page);

        if (rulePage.getRecords().isEmpty()) {
            return Result.error("暂无配送费规则，请先保存");
        }
        return Result.success(rulePage);
    }

    // ========== 2. 统一保存规则（核心：自动判断新增/修改） ==========
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Result<?> saveRiderRule(TRiderRule riderRule) {
        // 1. 字段合法性校验（金额不能为负）
        if (riderRule.getPerKmFee() != null && riderRule.getPerKmFee().compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("每公里配送费不能为负数");
        }
        if (riderRule.getDayFee() != null && riderRule.getDayFee().compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("8:00-20:00配送费不能为负数");
        }
        if (riderRule.getNightFee() != null && riderRule.getNightFee().compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("20:01-7:59配送费不能为负数");
        }

        // 2. 查询规则总数，判断新增/修改
        Integer ruleCount = riderRuleDao.countRiderRule();
        if (ruleCount == null || ruleCount == 0) {
            // 场景1：无规则 → 执行新增
            Integer addResult = riderRuleDao.addRiderRule(riderRule);
            if (addResult == null || addResult == 0) {
                return Result.error("新增配送费规则失败");
            }
            return Result.success("新增配送费规则成功");
        } else {
            // 场景2：有规则 → 执行修改（自动获取唯一规则ID）
            TRiderRule onlyRule = riderRuleDao.selectOnlyRiderRule();
            if (onlyRule == null) {
                return Result.error("规则数据异常，请重试");
            }
            riderRule.setRuleId(onlyRule.getRuleId()); // 自动填充唯一规则ID

            // 合并字段：未传入的字段保留原值
            BigDecimal newPerKmFee = (riderRule.getPerKmFee() == null) ? onlyRule.getPerKmFee() : riderRule.getPerKmFee();
            BigDecimal newDayFee = (riderRule.getDayFee() == null) ? onlyRule.getDayFee() : riderRule.getDayFee();
            BigDecimal newNightFee = (riderRule.getNightFee() == null) ? onlyRule.getNightFee() : riderRule.getNightFee();
            riderRule.setPerKmFee(newPerKmFee);
            riderRule.setDayFee(newDayFee);
            riderRule.setNightFee(newNightFee);

            // 执行修改
            Integer updateResult = riderRuleDao.updateRiderRule(riderRule);
            if (updateResult == null || updateResult == 0) {
                return Result.error("修改配送费规则失败（无字段需要更新）");
            }
            return Result.success("修改配送费规则成功");
        }
    }

    // ========== 3. 查询唯一规则（供前端回显） ==========
    @Override
    public Result<TRiderRule> getOnlyRiderRule() {
        TRiderRule onlyRule = riderRuleDao.selectOnlyRiderRule();
        if (onlyRule == null) {
            return Result.success(null); // 无规则时返回null，前端留空输入框
        }
        return Result.success(onlyRule);
    }
}
