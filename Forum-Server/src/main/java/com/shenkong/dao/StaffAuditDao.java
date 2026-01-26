package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Merchant;
import com.shenkong.entity.StaffAudit;
import com.shenkong.vo.StaffSchoolVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface StaffAuditDao extends BaseMapper<StaffAudit> {
    // 查询当前用户是否已经是服务人员
    @Select("select outUserTypeId from t_outuser where outUserId = #{outUserId}")
    Integer selectOutUser(Integer outUserId);
    // 查询所有服务人员审核信息
    @Select("select * from t_staffaudit where delflag = '0' limit #{offset}, #{pageSize}")
    List<StaffAudit> selectAll(@Param("offset") Integer offset, @Param("pageSize") Integer pageSize);
    // 查询总记录数
    @Select("select count(*) from t_staffaudit where delflag = '0'")
    Long  selectCount();

    // 添加服务人员学校
    Integer addStaffSchool(@Param("outUserId") Integer outUserId, @Param("ids") List<Integer> ids);
    // 查询学校名称
    @Select("select schoolName from t_school where schoolId = #{staffauditId}")
    String selectSchoolName(Integer staffauditId);
    // 查询学校名称
    @Select("select schoolId from t_staffaudit where outUserId = #{outUserId}")
    List<Integer> getIdByUserId(Integer outUserId);
    // 查询外部用户姓名
    @Select("select outUserName from t_outuser where outUserId = #{outUserId}")
    String selectOutUserName(Integer outUserId);

    // 通过服务人员审核后，更改用户表中该用户的用户类型
    @Update("update t_outuser set outUserTypeId = '2' where outUserId = #{outUserId}")
    Integer updateUserType(Integer outUserId);

    @Select("select serviceSchoolId from t_outuser_serviceschool where outUserId = #{outUserId}")
    List<Integer> selectSchoolLists(Integer outUserId);
    /**
     * 根据用户ID查询关联的所有校区（包含ID和名称）
     */
    List<StaffSchoolVO> selectSchoolsByUserId(@Param("outUserId") Integer outUserId);
    /**
     * 单纯删除：根据用户ID和具体的校区ID删除关联记录
     *
     */
    Integer deleteServiceSchool(@Param("outUserId") Integer outUserId, @Param("schoolId") Integer schoolId);

    @Insert("insert into t_outuser_serviceschool(outUserId,serviceSchoolId) values (#{outUserId},#{currentSchoolId})")
    Integer addStaffCurrentSchool(Integer outUserId, Integer currentSchoolId);

    // 查询当前用户当前校区的审核状态
    String getAuditStatus(Integer outUserId, Integer schoolId);
}
