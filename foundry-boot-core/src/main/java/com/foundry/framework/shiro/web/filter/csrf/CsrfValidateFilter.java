package com.foundry.framework.shiro.web.filter.csrf;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.session.Session;
import org.apache.shiro.web.filter.AccessControlFilter;
import com.foundry.common.constant.ShiroConstants;
import com.foundry.common.core.text.Convert;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.StringUtils;

/**
 * csrf过滤器（校验 POST 请求头 X-CSRF-Token 与会话 token 是否一致）
 *
 * @author itorac
 */
public class CsrfValidateFilter extends AccessControlFilter
{
    /**
     * 白名单链接
     */
    private List<String> csrfWhites;

    @Override
    protected boolean isAccessAllowed(ServletRequest request, ServletResponse response, Object mappedValue)
            throws Exception
    {
        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        if (!isAllowMethod(httpServletRequest))
        {
            return true;
        }
        if (StringUtils.matches(httpServletRequest.getServletPath(), csrfWhites))
        {
            return true;
        }
        return validateResponse(httpServletRequest, httpServletRequest.getHeader(ShiroConstants.X_CSRF_TOKEN));
    }

    public boolean validateResponse(HttpServletRequest request, String requestToken)
    {
        String sessionToken = "";
        try
        {
            Session shiroSession = SecurityUtils.getSubject().getSession(false);
            if (shiroSession != null)
            {
                sessionToken = Convert.toStr(shiroSession.getAttribute(ShiroConstants.CSRF_TOKEN), "");
            }
        }
        catch (Exception ignored)
        {
            // 会话未创建或不可用时回退 HttpSession
        }
        if (StringUtils.isEmpty(sessionToken))
        {
            HttpSession httpSession = request.getSession(false);
            if (httpSession != null)
            {
                sessionToken = Convert.toStr(httpSession.getAttribute(ShiroConstants.CSRF_TOKEN), "");
            }
        }
        if (StringUtils.isEmpty(requestToken) || StringUtils.isEmpty(sessionToken))
        {
            return false;
        }
        return MessageDigest.isEqual(sessionToken.getBytes(StandardCharsets.UTF_8),
                requestToken.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    protected boolean onAccessDenied(ServletRequest request, ServletResponse response) throws Exception
    {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
        ServletUtils.renderString(httpResponse, "{\"code\":403,\"msg\":\"" + MessageUtils.message("error.csrf.invalid") + "\"}");
        return false;
    }

    private boolean isAllowMethod(HttpServletRequest request)
    {
        return "POST".equalsIgnoreCase(request.getMethod())
                || "PUT".equalsIgnoreCase(request.getMethod())
                || "DELETE".equalsIgnoreCase(request.getMethod());
    }

    public List<String> getCsrfWhites()
    {
        return csrfWhites;
    }

    public void setCsrfWhites(List<String> csrfWhites)
    {
        this.csrfWhites = csrfWhites;
    }
}
