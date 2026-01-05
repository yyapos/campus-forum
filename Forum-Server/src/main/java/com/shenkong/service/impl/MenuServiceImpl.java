package com.shenkong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shenkong.dao.MenuDao;
import com.shenkong.dao.RoleDao;
import com.shenkong.dao.UserRoleDao;
import com.shenkong.dto.MenuDTO;
import com.shenkong.dto.MenuUpdateDTO;
import com.shenkong.entity.Menu;
import com.shenkong.entity.UserRole;
import com.shenkong.service.MenuService;
import com.shenkong.util.FileUploadUtil;
import com.shenkong.util.Result;
import com.shenkong.vo.MenuVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author 写你的名字
 * @Date 2025/12/2 上午11:30 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@Service
@Transactional(rollbackFor = Exception.class)
public class MenuServiceImpl extends ServiceImpl<MenuDao, Menu> implements MenuService {
        @Autowired
        private MenuDao menuDao;
    @Autowired
    private FileUploadUtil fileUploadUtil;
    private RoleDao roleDao;
    @Autowired
    private UserRoleDao userRoleDao;

    @Override
    public List<String> selectMenuPermsByMenuId(List<Integer> menuIds) {
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(Menu::getPermissions)
                .eq(Menu::getDelflag,"0")
                .ne(Menu::getPermissions,"");
        if(menuIds!=null && !menuIds.isEmpty()){
            wrapper.in(Menu::getMenuId,menuIds);

        }else {
            return Collections.emptyList();
        }
        return menuDao.selectList(wrapper)
                .stream().map(Menu::getPermissions)
                .distinct()
                .collect(Collectors.toList());
    }
    @Override
    public Result<IPage<MenuVO>> getListPage(Integer pageIndex, Integer pageSize) {
        Page<Menu> page = new Page<>(pageIndex, pageSize);
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Menu::getDelflag, "0")
                .eq(Menu::getPreId, 0)
                .orderByAsc(Menu::getSort);
        Page<Menu> menuPage = menuDao.selectPage(page, wrapper);

        List<MenuVO> parentVos = menuPage.getRecords().stream()
                .map(this::convertToMenuVOWithChildren)
                .collect(Collectors.toList());

        Page<MenuVO> pageVo = new Page<>();
        BeanUtils.copyProperties(menuPage, pageVo);
        pageVo.setRecords(parentVos);

        return Result.success(pageVo);
    }


    @Override
    public Result<IPage<MenuVO>> queryMenu(MenuDTO menuDTO) {
       Integer pageIndex = menuDTO.getPageIndex();
       Integer pageSize = menuDTO.getPageSize();
        Page<Menu> menuPage = new Page<>(pageIndex,pageSize);
        LambdaQueryWrapper<Menu> wrapper = new LambdaQueryWrapper<>();
        if(menuDTO.getMenuName()!=null && !menuDTO.getMenuName().isEmpty()){
            wrapper.like(Menu::getMenuName,menuDTO.getMenuName());
        }
        if(menuDTO.getStatus()!=null && !menuDTO.getStatus().isEmpty()){
            wrapper.eq(Menu::getStatus,menuDTO.getStatus());
        }
        wrapper.eq(Menu::getDelflag,"0");
        Page<Menu> page = page(menuPage, wrapper);
        List<MenuVO> vos = page.getRecords().stream().map(this::convertToMenuVOWithChildrenByStatus)
                .collect(Collectors.toList());
        Page<MenuVO> pageVo = new Page<>();
        BeanUtils.copyProperties(page,pageVo);
        pageVo.setRecords(vos);
        return Result.success(pageVo);

    }

    @Override
    public Result updateMenu(MenuUpdateDTO menuUpdateDTO) throws IOException {
        Integer menuId = menuUpdateDTO.getMenuId();
        if (menuId == null) {
            throw new IllegalArgumentException("菜单ID不能为空");
        }
        //查询原菜单，校验是否存在
        Menu oriMenu = getById(menuId);
        if (oriMenu == null) {
            throw new IllegalArgumentException("菜单不存在，ID：" + menuId);
        }
        Menu newMenu = new Menu();
        BeanUtils.copyProperties(oriMenu, newMenu);
        if (menuUpdateDTO.getIcon()!=null && ! menuUpdateDTO.getIcon().isEmpty()) {
            try {
                String newIcon = fileUploadUtil.uploadAvatar(menuUpdateDTO.getIcon());
                newMenu.setIcon(newIcon);
            } catch (Exception e) {
                throw new RuntimeException("图标上传失败：" + e.getMessage(), e); // 携带根异常
            }
        }
        // 4.2 菜单名称（非空则更新）
        if (StringUtils.hasText(menuUpdateDTO.getMenuName())) {
            newMenu.setMenuName(menuUpdateDTO.getMenuName());
        }
        if(menuUpdateDTO.getSort()!=null){
            newMenu.setSort(menuUpdateDTO.getSort());
        }
        if(StringUtils.hasText(menuUpdateDTO.getPermissions())){
            newMenu.setPermissions(menuUpdateDTO.getPermissions());
        }
        // 4.3 状态（非空则更新）
        if (menuUpdateDTO.getStatus() != null) {
            newMenu.setStatus(menuUpdateDTO.getStatus());
        }
        // 4.4 显示状态（非空则更新）
        if (menuUpdateDTO.getIsShow() != null) {
            newMenu.setIsShow(menuUpdateDTO.getIsShow());
        }
        // 5. 按【新菜单类型】处理特有字段（支持修改菜单类型）
        String targetMenuType = StringUtils.hasText(menuUpdateDTO.getMenuType())
                ? menuUpdateDTO.getMenuType()
                : oriMenu.getMenuType(); // 优先用DTO传的类型，无则用原类型

        switch (targetMenuType) {
            case "目录":
                if(StringUtils.hasText(menuUpdateDTO.getRoutingAddress())){
                    newMenu.setRoutingAddress((menuUpdateDTO.getRoutingAddress()));
                }
            case "菜单":
                // 菜单特有字段：组件路径、路由地址
                if (StringUtils.hasText(menuUpdateDTO.getComponentPath())) {
                    newMenu.setComponentPath(menuUpdateDTO.getComponentPath());
                }
                if (StringUtils.hasText(menuUpdateDTO.getRoutingAddress())) {
                    newMenu.setRoutingAddress(menuUpdateDTO.getRoutingAddress());
                }
                break;
            case "按钮":
                break;
            default:
                throw new IllegalArgumentException("不支持的菜单类型：" + targetMenuType);
        }
        boolean updateById = updateById(newMenu);
        if(!updateById)
        {
            throw new RuntimeException("更新菜单失败，菜单ID"+menuId);
        }
        return Result.success(newMenu);
    }

    @Override
    public Menu insertMenu(MenuUpdateDTO menuUpdateDTO){

        // 1. 核心参数非空校验（先挡掉无效请求）
        String menuName = menuUpdateDTO.getMenuName();
        if (!StringUtils.hasText(menuName)) {
            throw new IllegalArgumentException("菜单名称不能为空");
        }
        String menuType = menuUpdateDTO.getMenuType();
        if (!StringUtils.hasText(menuType)) {
            throw new IllegalArgumentException("菜单类型不能为空");
        }
        // 校验菜单类型是否合法
        if (!"目录".equals(menuType)
                && !"菜单".equals(menuType)
                && !"按钮".equals(menuType)) {
            throw new IllegalArgumentException("菜单类型不合法：" + menuType);
        }
        boolean exists = this.lambdaQuery().
                eq(Menu::getMenuName, menuName.trim()).
                eq(Menu::getMenuType,menuType).
                eq(Menu::getPreId,menuUpdateDTO.getPreId())
                .exists();
        if(exists){
            throw new IllegalArgumentException("菜单已存在"+menuName);
        }
        Menu menu = new Menu();
        BeanUtils.copyProperties(menuUpdateDTO,menu);
        //上传图
        if (menuUpdateDTO.getIcon()!=null) {
            try {
                String iconUrl = fileUploadUtil.uploadAvatar(menuUpdateDTO.getIcon());
                menu.setIcon(iconUrl);
            } catch (Exception e) {
                log.error("菜单【{}】图标上传失败");
                throw new RuntimeException("图标上传失败：" + e.getMessage(), e);
            }
        }

        menu.setPreId(menuUpdateDTO.getPreId());
        menu.setMenuName(menuUpdateDTO.getMenuName());
        menu.setStatus(menuUpdateDTO.getStatus());
        menu.setIsShow(menuUpdateDTO.getIsShow());
        menu.setMenuType(menuUpdateDTO.getMenuType());
        menu.setSort(menuUpdateDTO.getSort());
        menu.setPermissions(menuUpdateDTO.getPermissions());
        if("目录".equals(menuType)){
            menu.setRoutingAddress(menuUpdateDTO.getRoutingAddress().trim());
        }
        if ("菜单".equals(menuType)) {

//            if (!StringUtils.hasText(menuUpdateDTO.getRoutingAddress())) {
//                throw new IllegalArgumentException("菜单类型必须填写路由地址");
//            }
//            if (!StringUtils.hasText(menuUpdateDTO.getComponentPath())) {
//                throw new IllegalArgumentException("菜单类型必须填写组件路径");
//            }
            menu.setRoutingAddress(menuUpdateDTO.getRoutingAddress().trim());
            menu.setComponentPath(menuUpdateDTO.getComponentPath().trim());
        }
        boolean save = save(menu);
        if(save){
            System.out.println(menuType+"添加成功::"+menuUpdateDTO.getMenuName());
        }else {
            log.error("菜单新增失败"+menuName);
            throw new IllegalArgumentException("添加异常");
        }
        return menu;
    }

    @Override
    public Result deleteMenu(MenuDTO menuDTO) {
        Integer menuId = menuDTO.getMenuId();
        if(menuId==null){
            throw new IllegalArgumentException("菜单ID为空");
        }
        Menu deleteMenu = getById(menuId);
        if(deleteMenu==null){
            throw new IllegalArgumentException("菜单不存在");
        }

        if(deleteMenu.getDelflag()=="1"){
            return Result.error("菜单已被删除，请勿重复操作");
        }
        deleteMenu.setDelflag("1");
        boolean b = updateById(deleteMenu);
        if(!b){
            throw new RuntimeException("软删除失败");
        }
        return Result.success(deleteMenu);

    }

    @Override
    public List<String> getPermByRequestUrl(String requestUrl) {
        if(Objects.isNull(requestUrl)||requestUrl.isBlank()){
            return List.of();
        }
        String cleanUrl = requestUrl.trim().split("\\?")[0];
        String urlPrefix = cleanUrl.substring(0, cleanUrl.lastIndexOf("/") + 1);
        List<String> permissions = menuDao.seelctPermByRoutingAddress(cleanUrl, urlPrefix);
        return permissions.stream()
                .filter(perm -> perm != null && !perm.trim().isBlank())
                .map(String::trim)
                .distinct() // 去重
                .toList();
    }

    @Override
    public Result<List<MenuVO>> getmymenu(Integer userId) {

        List<Integer> roleIds = userRoleDao.selectRoleIdsByUserId(userId);
        if(CollectionUtils.isEmpty(roleIds)){
            return Result.error("没有角色");
        }


        List<Integer> menuids = menuDao.selectMenuIdsByRoleIds(roleIds);
        List<MenuVO> menuList = menuDao.getMenuListBymenuIds(menuids);
        //构建菜单id-> 菜单Vo的映射
       List<MenuVO> rootMenus = menuList.stream()
               .filter(menu->menu.getPreId()==0)
               .collect(Collectors.toList());
        //构建子菜单
        rootMenus=  rootMenus.stream()
                .map(rootMenu -> buildChildren(rootMenu, menuList))
                .collect(Collectors.toList());
        return Result.success(rootMenus);
    }
    private static MenuVO buildChildren(MenuVO parentVo,List<MenuVO> menuVOList){
        List<MenuVO> childMenus = menuVOList.stream()
                .filter(childMenu -> parentVo.getMenuId().equals(childMenu.getPreId()))
                .collect(Collectors.toList());
        if(!CollectionUtils.isEmpty(childMenus)){
            childMenus.stream()
                    .map(childMenu->buildChildren(childMenu,menuVOList))
                    .collect(Collectors.toList());
            parentVo.setChildren(childMenus);
        }else {
            parentVo.setChildren(List.of());
        }
        return parentVo;
    }

    /**
     * 递归方法：将Menu转为MenuVO，并查询所有子菜单（支持无限层级）
     */
    private MenuVO convertToMenuVOWithChildren(Menu menu) {
        // 1. 菜单基础信息转VO
        MenuVO menuVO = new MenuVO();
        BeanUtils.copyProperties(menu, menuVO);

        // 2. 查询当前菜单的直接子菜单（preId=当前菜单ID，未删除）
        LambdaQueryWrapper<Menu> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Menu::getDelflag, "0")
                .eq(Menu::getPreId, menu.getMenuId())
                .orderByAsc(Menu::getSort);
        List<Menu> childMenus = menuDao.selectList(childWrapper);

        // 3. 递归处理子菜单（子菜单的子菜单）
        if (!CollectionUtils.isEmpty(childMenus)) {
            List<MenuVO> childVos = childMenus.stream()
                    .map(this::convertToMenuVOWithChildren) // 递归调用，查询子菜单的子菜单
                    .collect(Collectors.toList());
            menuVO.setChildren(childVos); // 给当前VO设置子菜单
        } else {
            menuVO.setChildren(Collections.emptyList()); // 无子女菜单时设为空列表（避免null）
        }

        return menuVO;
    }
    private MenuVO convertToMenuVOWithChildrenByStatus(Menu menu) {
        // 1. 菜单基础信息转VO
        MenuVO menuVO = new MenuVO();
        BeanUtils.copyProperties(menu, menuVO);

        // 2. 查询当前菜单的直接子菜单（preId=当前菜单ID，未删除）
        LambdaQueryWrapper<Menu> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(Menu::getDelflag, "0")
                .eq(Menu::getStatus,"正常")
                .eq(Menu::getPreId, menu.getMenuId())
                .orderByAsc(Menu::getSort);
        List<Menu> childMenus = menuDao.selectList(childWrapper);

        // 3. 递归处理子菜单（子菜单的子菜单）
        if (!CollectionUtils.isEmpty(childMenus)) {
            List<MenuVO> childVos = childMenus.stream()
                    .map(this::convertToMenuVOWithChildren) // 递归调用，查询子菜单的子菜单
                    .collect(Collectors.toList());
            menuVO.setChildren(childVos); // 给当前VO设置子菜单
        } else {
            menuVO.setChildren(Collections.emptyList()); // 无子女菜单时设为空列表（避免null）
        }

        return menuVO;
    }

}
