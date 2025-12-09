package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.entity.TRiderRule;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RiderRuleDao {
    //查询所有已设置的配送费规则
    IPage<TRiderRule> selectRiderRuleByPage(Page<TRiderRule> page);
    // 新增规则
    @Insert("INSERT INTO t_rider_rule (ruleType, perKmFee, dayFee, nightFee, dayStart, dayEnd, isDefault) " +
            "VALUES (#{ruleType}, #{perKmFee}, #{dayFee}, #{nightFee}, #{dayStart}, #{dayEnd}, #{isDefault})")
    Integer addRiderRule(TRiderRule riderRule);

    // 修改规则
    Integer updateRiderRule(TRiderRule riderRule);

    // 根据ruleId查询单条规则（新增）
    @Select("SELECT ruleId, ruleType, perKmFee, dayFee, nightFee, dayStart, dayEnd, isDefault " +
            "FROM t_rider_rule WHERE ruleId = #{ruleId}")
    TRiderRule selectRiderRuleById(Integer ruleId);
}
