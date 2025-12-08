package com.shenkong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shenkong.dao.MenuDao;
import com.shenkong.dto.MenuDTO;
import com.shenkong.dto.MenuUpdateDTO;
import com.shenkong.entity.Menu;
import com.shenkong.service.MenuService;
import com.shenkong.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @Author 写你的名字
 * @Date 2025/12/2 下午12:02 （可以根据需要修改）
 * @Version 1.0 （版本号）
 */
@RestController
@RequestMapping("/menu")
public class MenuController {
    @Autowired
    private MenuService menuService;
    @Autowired
    private MenuDao menuDao;

    @GetMapping("/list")
//    @PreAuthorize("@ss.hasPermissions('sys:mana:menu')")
    public Result menuList(@RequestParam(value = "pageIndex" ,defaultValue = "1") Integer pageIndex,
                           @RequestParam(value="pageSize",defaultValue = "8") Integer pageSize){
       return   menuService.getListPage(pageIndex,pageSize);
    }
    @PostMapping("/query")
//    @PreAuthorize("@ss.hasPermissions('btn:menu:query')")
    public Result queryMenu(
            @RequestParam(value = "pageIndex",defaultValue = "1") Integer pageIndex,@RequestParam(value = "pageSize",defaultValue = "8")Integer pageSize,
            @RequestBody MenuDTO menuDTO){

        return menuService.queryMenu(pageIndex,pageSize,menuDTO);
    }
        @GetMapping("/getPre")
//        @PreAuthorize("@ss.hasPermissions('btn:menu:insert')")
        public Result getPre(){
            LambdaQueryWrapper<Menu> lambdaQueryWrapper = new LambdaQueryWrapper<>();

            lambdaQueryWrapper.eq(Menu::getDelflag,"0")
                    .in(Menu::getMenuType,"目录","菜单")
                    .orderByAsc(Menu::getSort);
            List<Menu> menus = menuDao.selectList(lambdaQueryWrapper);
            return Result.success(menus);
        }
    @PutMapping("/update")
//    @PreAuthorize("@ss.hasPermissions('btn:menu:update')")
    public Result updateMenu(@RequestPart(value = "menu") MenuUpdateDTO menuUpdateDTO,
                         @RequestPart(value = "icon",required = false) MultipartFile icon) throws IOException {
        menuUpdateDTO.setIcon(icon);
        return menuService.updateMenu(menuUpdateDTO);
    }
    @PostMapping("/insert")
//    @PreAuthorize("@ss.hasPermissions('btn:menu:insert')")
    public Result insertMenu(@RequestPart(value = "menu") MenuUpdateDTO menuUpdateDTO,
                                @RequestPart(value = "icon",required = false) MultipartFile icon) throws IOException {
        Result result = new Result();
        menuUpdateDTO.setIcon(icon);
        Menu menu = menuService.insertMenu(menuUpdateDTO);
        result.setMsg("菜单添加成功");
        result.setCode(200);
        result.setData(menu);
        return result;
    }
    @DeleteMapping("/delete")
//    @PreAuthorize("@ss.hasPermissions('btn:menu:delete')")
    public Result deleteMenu(@RequestBody MenuDTO menuDTO){
        return menuService.deleteMenu(menuDTO);
    }
}
