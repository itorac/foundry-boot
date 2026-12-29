package com.foundry.framework.shiro.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.foundry.common.exception.ServiceException;
import com.foundry.common.utils.MessageUtils;

/**
 * 单 IP 登录失败限流器（默认 10 分钟窗口内最多 30 次失败，单机内存实现，防止分布式撞库绕过账号锁定）。
 * 多实例部署时可结合前置网关限流；本组件属于业务服务层校验，不改动 Shiro 认证框架。
 */
@Component
public class LoginRateLimiter
{
    private static final int MAX_TRACKED_IPS = 10000;

    @Value("${foundry.security.login-max-attempts-per-ip:30}")
    private int maxAttempts;

    @Value("${foundry.security.login-attempt-window-seconds:600}")
    private long windowSeconds;

    private final Map<String, AttemptWindow> attempts = new ConcurrentHashMap<>();

    private static final class AttemptWindow
    {
        final AtomicLong count = new AtomicLong(0);
        volatile long windowStart;

        AttemptWindow(long start)
        {
            this.windowStart = start;
        }
    }

    public void check(String ip)
    {
        if (ip == null || maxAttempts <= 0)
        {
            return;
        }
        AttemptWindow w = attempts.get(ip);
        if (w != null)
        {
            long elapsed = System.currentTimeMillis() - w.windowStart;
            if (elapsed < windowSeconds * 1000L && w.count.get() >= maxAttempts)
            {
                throw new ServiceException(MessageUtils.message("login.ip.limit.exceed"));
            }
        }
    }

    public void recordFailure(String ip)
    {
        if (ip == null || maxAttempts <= 0)
        {
            return;
        }
        cleanupIfNeeded();
        long now = System.currentTimeMillis();
        attempts.compute(ip, (key, old) ->
        {
            if (old == null || now - old.windowStart >= windowSeconds * 1000L)
            {
                AttemptWindow fresh = new AttemptWindow(now);
                fresh.count.set(1);
                return fresh;
            }
            old.count.incrementAndGet();
            return old;
        });
    }

    public void clear(String ip)
    {
        if (ip != null)
        {
            attempts.remove(ip);
        }
    }

    private void cleanupIfNeeded()
    {
        if (attempts.size() < MAX_TRACKED_IPS)
        {
            return;
        }
        long now = System.currentTimeMillis();
        attempts.entrySet().removeIf(e -> now - e.getValue().windowStart >= windowSeconds * 1000L);
    }
}
