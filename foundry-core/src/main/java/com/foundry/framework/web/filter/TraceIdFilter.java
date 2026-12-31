package com.foundry.framework.web.filter;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.foundry.common.utils.PageUtils;

/**
 * 请求链路 ID 过滤器：写入日志 MDC 与响应头 X-Request-Id，便于问题追踪
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class TraceIdFilter extends OncePerRequestFilter
{
    private static final String TRACE_KEY = "traceId";

    /** 仅接受有限长度安全字符的外部传入 Request-Id，防止响应头注入与日志伪造 */
    private static final Pattern SAFE_ID = Pattern.compile("^[A-Za-z0-9_-]{8,64}$");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException
    {
        String traceId = request.getHeader("X-Request-Id");
        if (traceId == null || !SAFE_ID.matcher(traceId).matches())
        {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        MDC.put(TRACE_KEY, traceId);
        response.setHeader("X-Request-Id", traceId);
        try
        {
            filterChain.doFilter(request, response);
        }
        finally
        {
            MDC.remove(TRACE_KEY);
            PageUtils.clearPage();
        }
    }
}
