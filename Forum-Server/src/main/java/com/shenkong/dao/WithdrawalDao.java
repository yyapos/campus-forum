package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shenkong.dto.WithdrawalDTO;
import com.shenkong.entity.Withdrawal;
import com.shenkong.vo.PageResult;
import com.shenkong.vo.WithdrawalVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/8 下午5:52 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface WithdrawalDao extends BaseMapper<Withdrawal> {
   List<WithdrawalVO>getList(@Param("pageIndex")Integer pageIndex,@Param("pageSize")Integer pageSize);
    Long getListCount();
    List<WithdrawalVO> queryList(@Param("pageIndex")Integer pageIndex,@Param("pageSize")Integer pageSize,@Param("name") String name);
    Long getqueryListCount(@Param("name")String outUserName);
}
