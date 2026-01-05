package com.shenkong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shenkong.dto.MenuDTO;
import com.shenkong.dto.MenuUpdateDTO;
import com.shenkong.entity.Menu;
import com.shenkong.util.Result;
import com.shenkong.vo.MenuVO;

import java.io.IOException;
import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/2 上午11:29 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
public interface MenuService extends IService<Menu> {
    //根据menuId查询菜单权限标识
    List<String> selectMenuPermsByMenuId(List<Integer> menuIds);

    Result<IPage<MenuVO>> getListPage(Integer pageIndex, Integer pageSize);

    Result<IPage<MenuVO>> queryMenu(MenuDTO menuDTO);

    Result updateMenu(MenuUpdateDTO menuUpdateDTO) throws IOException;

    Menu insertMenu(MenuUpdateDTO menuUpdateDTO) throws IOException;

    Result deleteMenu(MenuDTO menuDTO);

    List<String> getPermByRequestUrl(String requestUrl);

    Result<List<MenuVO>> getmymenu(List<Integer> roleIds);
}
