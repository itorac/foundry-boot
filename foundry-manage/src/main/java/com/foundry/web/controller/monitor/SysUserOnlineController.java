package com.foundry.web.controller.monitor;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import org.apache.shiro.authz.annotation.Logical;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.annotation.Log;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.page.TableDataInfo;
import com.foundry.common.core.session.OnlineSession;
import com.foundry.common.core.text.Convert;
import com.foundry.common.enums.BusinessType;
import com.foundry.common.enums.OnlineStatus;
import com.foundry.common.utils.ShiroUtils;
import com.foundry.framework.shiro.session.OnlineSessionDAO;
import com.foundry.system.domain.SysUserOnline;
import com.foundry.system.service.ISysUserOnlineService;

/**
 * 在线用户监控
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/monitor/online")
public class SysUserOnlineController extends BaseController
{
    private String prefix = "monitor/online";

    @Autowired
    private ISysUserOnlineService userOnlineService;

    @Autowired
    private OnlineSessionDAO onlineSessionDAO;

    /**
     * online
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：monitor:online:view</p>
     * @return 视图名称
     */
    @RequiresPermissions("monitor:online:view")
    @GetMapping()
    public String online()
    {
        return prefix + "/online";
    }

    /**
     * 查询列表
     *
     * <p>请求方式：HTTP　路径：/list</p>
     * <p>权限标识：monitor:online:list</p>
     * @param userOnline 请求参数
     * @return TableDataInfo
     */
    @RequiresPermissions("monitor:online:list")
    @PostMapping("/list")
    @ResponseBody
    public TableDataInfo list(SysUserOnline userOnline)
    {
        startPage();
        List<SysUserOnline> list = userOnlineService.selectUserOnlineList(userOnline);
        return getDataTable(list);
    }

    /**
     * batchForceLogout（在线用户）
     *
     * <p>请求方式：HTTP　路径：/batchForceLogout</p>
     * @param ids 请求参数
     * @return AjaxResult
     */
    @RequiresPermissions(value = { "monitor:online:batchForceLogout", "monitor:online:forceLogout" }, logical = Logical.OR)
    @Log(title = "在线用户", businessType = BusinessType.FORCE)
    @PostMapping("/batchForceLogout")
    @ResponseBody
    public AjaxResult batchForceLogout(String ids)
    {
        for (String sessionId : Convert.toStrArray(ids))
        {
            SysUserOnline online = userOnlineService.selectOnlineById(sessionId);
            if (online == null)
            {
                return error("用户已下线");
            }
            OnlineSession onlineSession = (OnlineSession) onlineSessionDAO.readSession(online.getSessionId());
            if (onlineSession == null)
            {
                return error("用户已下线");
            }
            if (sessionId.equals(ShiroUtils.getSessionId()))
            {
                return error("当前登录用户无法强退");
            }
            onlineSessionDAO.delete(onlineSession);
            online.setStatus(OnlineStatus.off_line);
            online.setSessionData(null);
            userOnlineService.saveOnline(online);
            userOnlineService.removeUserCache(online.getLoginName(), sessionId);
        }
        return success();
    }
}
