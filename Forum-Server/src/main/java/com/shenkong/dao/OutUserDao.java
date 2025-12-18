package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Outuser;
import com.shenkong.entity.School;
import com.shenkong.vo.OutuserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.security.core.parameters.P;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午2:08 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface OutUserDao extends BaseMapper<Outuser> {
    List<OutuserVO> getOutUserListByPage(@Param("pageIndex") Integer start, @Param("pageSize") Integer size);

    Long getOutUserTotalCount();

    //------------------------------
    List<OutuserVO> queryOutUser(@Param("pageIndex") Integer start , @Param("pageSize") Integer size, @Param("outUserName")String outUserName, @Param("tel")String tel);
    Long queryOutUserCount(
            @Param("outUserName") String outUserName,
            @Param("tel") String tel
    );

    List<OutuserVO> getAllBlack(@Param("pageIndex") Integer start ,@Param("pageSize") Integer size);
    Long getAllBlackCount();

    List<OutuserVO> queryBlackUser(@Param("pageIndex") Integer start,@Param("pageSize") Integer size,@Param("outUserName")String outUserName,@Param("tel")String tel);
    Long queryBlackUserCount(@Param("outUserName") String outUserName,@Param("tel")String tel);



    //----------------------------
    Integer selectSchoolIdBySchoolName(@Param("schoolName")String schoolName);
    Boolean insertSchool(@Param("schoolName")String schoolName);
    List<School> getAllSchool();

    //0---------------------------
    String selectStatusById(@Param("outUserId") Integer outUserId);
}
