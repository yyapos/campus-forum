package com.shenkong.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.entity.TRiderRule;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RiderRuleDao {
    // 1. 分页查询规则（实际仅返回1条）
    IPage<TRiderRule> selectRiderRuleByPage(Page<TRiderRule> page);

    // 2. 新增规则
    @Insert("INSERT INTO t_rider_rule (perKmFee, dayFee, nightFee) VALUES (#{perKmFee}, #{dayFee}, #{nightFee})")
    Integer addRiderRule(TRiderRule riderRule);

    // 3. 动态修改规则（仅更新非空字段）
    Integer updateRiderRule(TRiderRule riderRule);

    // 4. 根据ID查询规则
    @Select("SELECT ruleId, perKmFee, dayFee, nightFee FROM t_rider_rule WHERE ruleId = #{ruleId}")
    TRiderRule selectRiderRuleById(Integer ruleId);

    // 5. 查询规则总数（判断是否已存在）
    @Select("SELECT COUNT(1) FROM t_rider_rule")
    Integer countRiderRule();

    // 6. 查询唯一的规则（非分页）
    @Select("SELECT ruleId, perKmFee, dayFee, nightFee FROM t_rider_rule LIMIT 1")
    TRiderRule selectOnlyRiderRule();
}
