package com.foundry.framework.config;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

import java.util.Locale;

/**
 * 生产环境启动前置自检：在任何 Bean（如 Druid 数据源连接池）实例化之前执行。
 * 未通过校验时容器尚未创建任何资源线程，JVM 可立即干净退出（非零退出码）。
 */
public class ProductionSecurityInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext>
{
    @Override
    public void initialize(ConfigurableApplicationContext applicationContext)
    {
        Environment env = applicationContext.getEnvironment();
        for (String profile : env.getActiveProfiles())
        {
            if ("prod".equalsIgnoreCase(profile))
            {
                ProductionSecurityGuard.validate(env);
                return;
            }
        }
    }
}
