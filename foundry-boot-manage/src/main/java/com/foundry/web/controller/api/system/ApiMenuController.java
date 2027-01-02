package com.foundry.web.controller.api.system;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.entity.SysMenu;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.system.service.ISysMenuService;
import lombok.RequiredArgsConstructor;

/**
 * 前端分离（Vue）菜单路由接口。
 *
 * <p>直接复用旧后台首页的菜单来源 {@link ISysMenuService#selectMenusByUser(SysUser)}，
 * 与旧后台渲染的菜单树一致（含目录、菜单、图标、url、权限标识与多语言翻译）。
 * sys_menu 数据只维护一份，旧后台与 Vue 同时生效。</p>
 *
 * @author itorac
 */
@RestController
@RequestMapping("/manage/api/menu")
@RequiredArgsConstructor
public class ApiMenuController extends BaseController
{
    private final ISysMenuService menuService;

    /**
     * 当前用户可见菜单树（已按角色/权限过滤并按父级组装为树）。
     */
    @GetMapping("/routers")
    public AjaxResult routers()
    {
        SysUser user = getSysUser();
        if (user == null)
        {
            return AjaxResult.error(401, "未登录或登录超时，请重新登录");
        }
        List<SysMenu> menus = menuService.selectMenusByUser(user);
        return AjaxResult.success(menus);
    }
}
