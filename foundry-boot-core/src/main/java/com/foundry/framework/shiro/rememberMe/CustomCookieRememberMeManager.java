package com.foundry.framework.shiro.rememberMe;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.subject.PrincipalCollection;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.subject.SubjectContext;
import org.apache.shiro.web.mgt.CookieRememberMeManager;
import org.springframework.beans.factory.ObjectProvider;
import com.foundry.common.core.domain.entity.SysRole;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.framework.shiro.service.SysLoginService;

/**
 * 自定义CookieRememberMeManager
 *
 * @author itorac
 */
@Slf4j
public class CustomCookieRememberMeManager extends CookieRememberMeManager
{
    private ObjectProvider<SysLoginService> loginServiceProvider;

    public void setLoginServiceProvider(ObjectProvider<SysLoginService> loginServiceProvider)
    {
        this.loginServiceProvider = loginServiceProvider;
    }

    /**
     * 记住我时去掉角色的permissions权限字符串，防止http请求头过大。
     */
    @Override
    protected void rememberIdentity(Subject subject, PrincipalCollection principalCollection)
    {
        Map<SysRole, Set<String>> rolePermissions = new HashMap<>();
        // 清除角色的permissions权限字符串
        for (Object principal : principalCollection)
        {
            if (principal instanceof SysUser)
            {
                List<SysRole> roles = ((SysUser) principal).getRoles();
                for (SysRole role : roles)
                {
                    rolePermissions.put(role, role.getPermissions());
                    role.setPermissions(null);
                }
            }
        }
        byte[] bytes = convertPrincipalsToBytes(principalCollection);
        // 恢复角色的permissions权限字符串
        for (Object principal : principalCollection)
        {
            if (principal instanceof SysUser)
            {
                List<SysRole> roles = ((SysUser) principal).getRoles();
                for (SysRole role : roles)
                {
                    role.setPermissions(rolePermissions.get(role));
                }
            }
        }
        rememberSerializedIdentity(subject, bytes);
    }

    /**
     * 取记住我身份时恢复角色permissions权限字符串。
     */
    @Override
    public PrincipalCollection getRememberedPrincipals(SubjectContext subjectContext)
    {
        PrincipalCollection principals;
        try
        {
            principals = super.getRememberedPrincipals(subjectContext);
        }
        catch (InvalidRememberMeCookieException e)
        {
            // Shiro 3 的 RememberMe 使用 AES-GCM 加密，Cookie 被其他应用覆盖、密钥变更或内容损坏时会 Tag mismatch；
            // 这里只记一行 WARN（不打印整段堆栈），无效 Cookie 已由 onRememberedPrincipalFailure 清除
            Throwable cause = e.getCause();
            String reason = cause != null && cause.getCause() != null ? cause.getCause().getMessage()
                    : (cause != null ? cause.getMessage() : e.getMessage());
            log.warn("忽略无效的 RememberMe Cookie（密钥不一致、被其他应用覆盖或已过期），已清除: {}", reason);
            return null;
        }
        if (principals == null || principals.isEmpty())
        {
            return principals;
        }
        for (Object principal : principals)
        {
            if (principal instanceof SysUser)
            {
                loginServiceProvider.getObject().setRolePermission((SysUser) principal);
            }
        }
        return principals;
    }

    /**
     * RememberMe Cookie 解密/反序列化失败：清除无效 Cookie 后改抛精简异常，
     * 避免 Shiro 输出冗长告警与大段异常堆栈。
     */
    @Override
    protected PrincipalCollection onRememberedPrincipalFailure(RuntimeException e, SubjectContext context)
    {
        forgetIdentity(context);
        throw new InvalidRememberMeCookieException(e);
    }

    private static final class InvalidRememberMeCookieException extends RuntimeException
    {
        private static final long serialVersionUID = 1L;

        InvalidRememberMeCookieException(Throwable cause)
        {
            super(cause);
        }
    }
}
