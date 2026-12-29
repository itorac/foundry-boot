package com.foundry.framework.shiro.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.test.util.ReflectionTestUtils;
import com.foundry.common.utils.spring.SpringUtils;
import static org.mockito.Mockito.*;
import com.foundry.common.exception.ServiceException;

class LoginRateLimiterTest
{
    @AfterEach
    void tearDown()
    {
        ReflectionTestUtils.setField(SpringUtils.class, "beanFactory", null);
    }

    @Test
    void shouldRejectWhenFailuresReachLimitAndRecoverAfterClear()
    {
        ResourceBundleMessageSource ms = new ResourceBundleMessageSource();
        ms.setBasename("i18n/messages");
        ms.setDefaultEncoding("UTF-8");
        ms.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);
        ms.setFallbackToSystemLocale(false);
        ConfigurableListableBeanFactory bf = mock(ConfigurableListableBeanFactory.class);
        when(bf.getBean(MessageSource.class)).thenReturn(ms);
        ReflectionTestUtils.setField(SpringUtils.class, "beanFactory", bf);

        LoginRateLimiter limiter = new LoginRateLimiter();
        ReflectionTestUtils.setField(limiter, "maxAttempts", 3);
        ReflectionTestUtils.setField(limiter, "windowSeconds", 600L);

        for (int i = 0; i < 3; i++)
        {
            assertDoesNotThrow(() -> limiter.check("10.0.0.1"));
            limiter.recordFailure("10.0.0.1");
        }
        ServiceException ex = assertThrows(ServiceException.class, () -> limiter.check("10.0.0.1"));
        assertEquals("登录尝试过于频繁，请10分钟后再试", ex.getMessage());

        // 不同 IP 不受影响
        assertDoesNotThrow(() -> limiter.check("10.0.0.2"));

        limiter.clear("10.0.0.1");
        assertDoesNotThrow(() -> limiter.check("10.0.0.1"));
    }
}
