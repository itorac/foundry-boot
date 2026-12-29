package com.foundry.web.controller.monitor;

import lombok.extern.slf4j.Slf4j;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.foundry.common.core.controller.BaseController;

/**
 * druid 监控
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/monitor/data")
public class DruidController extends BaseController
{
    private String prefix = "/druid";

    /**
     * 首页
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：monitor:data:view</p>
     * @return 视图名称
     */
    @RequiresPermissions("monitor:data:view")
    @GetMapping()
    public String index()
    {
        return redirect(prefix + "/index.html");
    }
}
