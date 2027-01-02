package com.foundry.framework.shiro.web.filter;

import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.apache.shiro.session.SessionException;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.ObjectProvider;
import com.foundry.common.constant.Constants;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.ShiroUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.manager.AsyncManager;
import com.foundry.framework.manager.factory.AsyncFactory;
import com.foundry.system.service.ISysUserOnlineService;

/**
 * 退出过滤器
 * 
 * @author itorac
 */
@Slf4j
public class LogoutFilter extends org.apache.shiro.web.filter.authc.LogoutFilter
{

    /**
     * 退出后重定向的地址
     */
    private String loginUrl;

    private ObjectProvider<ISysUserOnlineService> userOnlineServiceProvider;

    public void setUserOnlineServiceProvider(ObjectProvider<ISysUserOnlineService> userOnlineServiceProvider)
    {
        this.userOnlineServiceProvider = userOnlineServiceProvider;
    }

    public String getLoginUrl()
    {
        return loginUrl;
    }

    public void setLoginUrl(String loginUrl)
    {
        this.loginUrl = loginUrl;
    }

    @Override
    protected boolean preHandle(ServletRequest request, ServletResponse response) throws Exception
    {
        try
        {
            Subject subject = getSubject(request, response);
            String redirectUrl = getRedirectUrl(request, response, subject);
            try
            {
                SysUser user = ShiroUtils.getSysUser();
                if (StringUtils.isNotNull(user))
                {
                    String loginName = user.getLoginName();
                    // 记录用户退出日志
                    AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.LOGOUT, MessageUtils.message("user.logout.success")));
                    // 清理缓存
                    userOnlineServiceProvider.getObject().removeUserCache(loginName, ShiroUtils.getSessionId());
                }
                // 退出登录
                subject.logout();
            }
            catch (SessionException ise)
            {
                log.error("logout fail.", ise);
            }
            issueRedirect(request, response, redirectUrl);
        }
        catch (Exception e)
        {
            log.error("Encountered session exception during logout.  This can generally safely be ignored.", e);
        }
        return false;
    }

    /**
     * 退出跳转URL
     */
    @Override
    protected String getRedirectUrl(ServletRequest request, ServletResponse response, Subject subject)
    {
        String url = getLoginUrl();
        if (StringUtils.isNotEmpty(url))
        {
            return url;
        }
        return super.getRedirectUrl(request, response, subject);
    }
}
