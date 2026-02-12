package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.PNotice;
import com.shenkong.entity.Partner;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * @Author 写你的名字
 * @Date 2026/1/19 上午11:22 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface PLDao extends BaseMapper<Partner> {
    List<PNotice> getAllNotice(@Param("partnerId") Integer partnerId);
    /**
     * 批量插入合伙人校区关联
     */
    @Insert("<script>" +
            "INSERT IGNORE INTO t_partner_school (partnerId, schoolId) VALUES " +
            "<foreach collection='list' item='item' separator=','> " +
            "(#{item.partnerId}, #{item.schoolId}) " +
            "</foreach>" +
            "</script>")
    void batchInsertPartnerSchool(@Param("list") List<Map<String, Integer>> list);

    /**
     * 查询合伙人已关联的校区ID
     */
    @Select("SELECT schoolId FROM t_partner_school WHERE partnerId = #{partnerId}")
    List<Integer> getSchoolIdsByPartnerId(@Param("partnerId") Integer partnerId);
}
