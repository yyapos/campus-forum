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
    //新增配送费规则
    @Insert("INSERT INTO t_rider_rule (ruleType, perKmFee, dayFee, nightFee, dayStart, dayEnd, isDefault) " +
            "VALUES (#{ruleType}, #{perKmFee}, #{dayFee}, #{nightFee}, #{dayStart}, #{dayEnd}, #{isDefault})")
    Integer addRiderRule(TRiderRule riderRule);

    //更新配送费规则（根据ruleId）
    @Update("UPDATE t_rider_rule SET ruleType=#{ruleType}, perKmFee=#{perKmFee}, dayFee=#{dayFee}, nightFee=#{nightFee}, " +
            "dayStart=#{dayStart}, dayEnd=#{dayEnd}, isDefault=#{isDefault} WHERE ruleId=#{ruleId}")
    Integer updateRiderRule(TRiderRule riderRule);
}
