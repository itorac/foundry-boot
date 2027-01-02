package com.foundry.framework.shiro.web.filter;

import java.io.IOException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.shiro.web.filter.authc.UserFilter;
import com.foundry.common.utils.ServletUtils;

/**
 * 前端分离接口（/manage/api/**）鉴权过滤器。
 *
 * <p>判定逻辑与旧后台使用的 Shiro {@code user} 过滤器一致（已认证或记住我用户可通过），
 * 区别在于未登录时不再重定向到登录页，而是返回 HTTP 401 + JSON，
 * 便于 Vue 等 SPA 拦截器统一处理。</p>
 *
 * @author itorac
 */
public class ApiAuthFilter extends UserFilter
{
    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws IOException
    {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        ServletUtils.renderString(httpResponse, "{\"code\":401,\"msg\":\"未登录或登录超时，请重新登录\"}");
        return false;
    }
}
