package com.foundry.framework.shiro.service;

import java.util.concurrent.atomic.AtomicInteger;
import org.apache.shiro.cache.Cache;
import org.apache.shiro.cache.CacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import com.foundry.common.constant.Constants;
import com.foundry.common.constant.ShiroConstants;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.exception.user.UserPasswordNotMatchException;
import com.foundry.common.exception.user.UserPasswordRetryLimitExceedException;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.common.utils.security.Md5Utils;
import com.foundry.framework.manager.AsyncManager;
import com.foundry.framework.manager.factory.AsyncFactory;
import com.foundry.system.mapper.SysUserMapper;
import jakarta.annotation.PostConstruct;

/**
 * 登录密码方法（BCrypt 哈希 + 兼容旧 MD5 平滑升级，仍由 Shiro 认证链路调用）
 *
 * @author itorac
 */
@Component
public class SysPasswordService
{
    private static final Logger log = LoggerFactory.getLogger(SysPasswordService.class);

    private final BCryptPasswordEncoder bCryptEncoder = new BCryptPasswordEncoder();

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private SysUserMapper userMapper;

    private Cache<String, AtomicInteger> loginRecordCache;

    @Value(value = "${user.password.maxRetryCount}")
    private String maxRetryCount;

    @PostConstruct
    public void init()
    {
        loginRecordCache = cacheManager.getCache(ShiroConstants.LOGIN_RECORD_CACHE);
    }

    public void validate(SysUser user, String password)
    {
        String loginName = user.getLoginName();

        AtomicInteger retryCount = loginRecordCache.get(loginName);

        if (retryCount == null)
        {
            retryCount = new AtomicInteger(0);
            loginRecordCache.put(loginName, retryCount);
        }
        if (retryCount.incrementAndGet() > Integer.valueOf(maxRetryCount).intValue())
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.LOGIN_FAIL, MessageUtils.message("user.password.retry.limit.exceed", maxRetryCount)));
            throw new UserPasswordRetryLimitExceedException(Integer.valueOf(maxRetryCount).intValue());
        }

        if (!matches(user, password))
        {
            AsyncManager.me().execute(AsyncFactory.recordLogininfor(loginName, Constants.LOGIN_FAIL, MessageUtils.message("user.password.retry.limit.count", retryCount)));
            loginRecordCache.put(loginName, retryCount);
            throw new UserPasswordNotMatchException();
        }
        else
        {
            clearLoginRecordCache(loginName);
            upgradePasswordIfNeeded(user, password);
        }
    }

    public boolean matches(SysUser user, String rawPassword)
    {
        if (user == null || StringUtils.isEmpty(rawPassword) || StringUtils.isEmpty(user.getPassword()))
        {
            return false;
        }
        String stored = user.getPassword();
        if (isBCrypt(stored))
        {
            return bCryptEncoder.matches(rawPassword, stored);
        }
        return stored.equalsIgnoreCase(encryptMd5(user.getLoginName(), rawPassword, user.getSalt()));
    }

    /**
     * 登录成功后，若账号仍为旧版 MD5 哈希则自动升级为 BCrypt 并写回数据库（不改变密码更新时间，避免干扰密码策略提示）
     */
    public void upgradePasswordIfNeeded(SysUser user, String rawPassword)
    {
        if (user == null || StringUtils.isEmpty(rawPassword) || isBCrypt(user.getPassword()))
        {
            return;
        }
        try
        {
            String encoded = encryptPassword(user.getLoginName(), rawPassword, user.getSalt());
            if (userMapper.updatePasswordHash(user.getUserId(), encoded) > 0)
            {
                user.setPassword(encoded);
                log.info("用户[{}]登录密码哈希已由 MD5 自动升级为 BCrypt", user.getLoginName());
            }
        }
        catch (Exception e)
        {
            // 哈希升级为旁路增强，若数据库未执行密码列扩容等迁移导致失败，不影响本次正常登录
            log.warn("用户[{}]密码哈希升级未成功（请确认已执行 Flyway V2 或 password 列为 varchar(100)）: {}",
                    user.getLoginName(), e.getMessage());
        }
    }

    public static boolean isBCrypt(String hash)
    {
        return hash != null && hash.length() == 60
                && (hash.startsWith("$2a$") || hash.startsWith("$2b$") || hash.startsWith("$2y$"));
    }

    public void clearLoginRecordCache(String loginName)
    {
        loginRecordCache.remove(loginName);
    }

    /**
     * 生成新密码哈希：统一使用 BCrypt（内置随机盐，不依赖外部 salt）
     */
    public String encryptPassword(String loginName, String password, String salt)
    {
        return bCryptEncoder.encode(password);
    }

    /**
     * 旧版 MD5(loginName+password+salt) 算法，仅用于历史密码登录兼容校验
     */
    private String encryptMd5(String loginName, String password, String salt)
    {
        return Md5Utils.hash(loginName + password + salt);
    }
}
