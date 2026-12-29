package com.foundry.framework.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.core.env.Environment;

/**
 * 生产环境启动安全配置校验（纯函数，由 ProductionSecurityInitializer 在 Bean 实例化之前调用）。
 * 数据库弱口令或 RememberMe 密钥缺失时直接抛出异常终止启动。
 */
public final class ProductionSecurityGuard
{
    private static final Set<String> WEAK_PASSWORDS = Set.of("123456", "password", "admin123", "change-me-please");

    private ProductionSecurityGuard()
    {
    }

    public static void validate(Environment environment)
    {
        List<String> problems = new ArrayList<>();

        String dbPassword = environment.getProperty("spring.datasource.druid.master.password");
        if (dbPassword == null || dbPassword.isBlank() || WEAK_PASSWORDS.contains(dbPassword))
        {
            problems.add("DB_PASSWORD 未设置或使用了弱口令默认值（123456/change-me-please）");
        }

        String cipherKey = environment.getProperty("shiro.cookie.cipherKey");
        if (cipherKey == null || cipherKey.isBlank())
        {
            problems.add("SHIRO_CIPHER_KEY 未设置（生产环境必须配置固定的 128 位 AES Base64 密钥，避免重启后 RememberMe 失效）");
        }

        if (!problems.isEmpty())
        {
            throw new IllegalStateException("生产安全配置检查未通过，拒绝启动：\n - " + String.join("\n - ", problems));
        }
    }
}
