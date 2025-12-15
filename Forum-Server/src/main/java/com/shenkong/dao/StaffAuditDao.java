package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface StaffAuditDao extends BaseMapper<StaffAudit> {
    @Select("select outUserTypeId from t_outuser where outUserId = #{outUserId}")
    Integer selectOutUser(Integer outUserId);

    @Select("select merchantId from t_merchant where area = #{area}")
    List<Merchant> selectMerchantByArea(String area);

    @Select("select * from t_staffaudit where delflag = '0' limit #{pageNum},#{pageSize}")
    List<StaffAudit> selectAll(Integer pageNum, Integer pageSize);

    @Select("select count(*) from t_staffaudit where delflag = '0'")
    Long  selectCount();

    @Update("update t_outuser set area = #{area},paymentAccount = #{paymentAccount},merchantId=#{merchantId} where outUserId = #{outUserId}")
    Integer updateOutUser(String  area, String paymentAccount, Integer merchantId, Integer outUserId);

    @Select("select merchantName from t_merchant WHERE merchantId = #{merchantId}")
    String getName(Integer merchantId);



    Integer addStaffSchool(@Param("outUserId") Integer outUserId, @Param("ids") List<Integer> ids);

    @Select("select schoolName from t_school where schoolId = #{staffauditId}")
    String selectSchoolName(Integer staffauditId);

    @Select("select serviceSchoolId from t_outuser_serviceschool where outUserId = #{outUserId}")
    List<Integer> getIdByUserId(Integer outUserId);
}
