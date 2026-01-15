package com.shenkong.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shenkong.entity.Menu;
import com.shenkong.vo.MenuVO;
import com.shenkong.vo.RefreshVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/2 上午9:33 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Mapper
public interface MenuDao extends BaseMapper<Menu> {
    //根据角色id查询可见菜单

    List<Integer> selectMenuIdsByRoleIds(@Param("roleIds") List<Integer> roleIds);
    List<MenuVO> getMenuListBymenuIds(@Param("menuIds")List<Integer> menus);
//
//    @Select("SELECT permissions FROM t_menu " +
//            "WHERE accessPath = #{url} " + // 仅用accessPath匹配URL
//            "AND status = '正常' " +
//            "AND delflag = '0'")
//    String selectPermByAccessPath(@Param("url") String url);
        List<String> seelctPermByRoutingAddress(@Param("cleanUrl") String cleanUrl,
                                                @Param("urlPrefix")String urlPerfix);
        List<RefreshVO> getMenuNameByIds(@Param("menuIds")List<Integer> menuIds);
}


