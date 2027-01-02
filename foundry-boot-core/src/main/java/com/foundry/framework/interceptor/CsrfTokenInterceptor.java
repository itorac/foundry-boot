package com.foundry.framework.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;
import com.foundry.common.constant.ShiroConstants;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.StringUtils;

/**
 * 保证每次请求在 HttpSession 中持有 CSRF Token（供模板 meta[name=csrf-token] 读取）。
 * 与 CsrfValidateFilter 配合完成校验闭环，不依赖也不修改 Shiro 会话实现。
 */
public class CsrfTokenInterceptor implements HandlerInterceptor
{
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
    {
        HttpSession session = request.getSession();
        Object token = session.getAttribute(ShiroConstants.CSRF_TOKEN);
        if (!(token instanceof String) || StringUtils.isEmpty((String) token))
        {
            session.setAttribute(ShiroConstants.CSRF_TOKEN, ServletUtils.generateToken());
        }
        return true;
    }
}
