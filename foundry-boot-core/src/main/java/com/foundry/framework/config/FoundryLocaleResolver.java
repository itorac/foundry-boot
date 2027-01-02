package com.foundry.framework.config;

import java.util.Locale;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

/**
 * 后台多语言解析器
 * <p>优先级：?lang= > Session > Cookie(foundry_lang) > 浏览器/区域/服务器自动识别 > 默认语言。
 * 通过 ?lang= 显式切换时同时写入 Session 与 Cookie，刷新和跨页面保持用户选择。</p>
 */
public class FoundryLocaleResolver implements LocaleResolver
{
    /** 当前请求解析出的语言编码，供控制器/模板读取 */
    public static final String LANG_REQUEST_ATTR = FoundryLocaleResolver.class.getName() + ".LANG";

    /** 后台显式语言选择（Session） */
    public static final String ADMIN_LANG_SESSION_ATTR = FoundryLocaleResolver.class.getName() + ".ADMIN_LANG";

    /** 后台语言偏好 Cookie */
    public static final String LANG_COOKIE = "foundry_lang";

    private final I18nProperties i18nProperties;

    private final LocaleDetectionService localeDetectionService;

    public FoundryLocaleResolver(I18nProperties i18nProperties, LocaleDetectionService localeDetectionService)
    {
        this.i18nProperties = i18nProperties;
        this.localeDetectionService = localeDetectionService;
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request)
    {
        String lang = resolveLang(request);
        request.setAttribute(LANG_REQUEST_ATTR, lang);
        return i18nProperties.toLocale(lang);
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale)
    {
        String lang = i18nProperties.langOf(locale);
        try
        {
            request.getSession().setAttribute(ADMIN_LANG_SESSION_ATTR, lang);
            request.getSession().setAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME, locale);
        }
        catch (RuntimeException ignored)
        {
            // 会话切换/失效时仅依赖 Cookie 保存语言偏好
        }
        if (response != null)
        {
            Cookie cookie = new Cookie(LANG_COOKIE, lang);
            String contextPath = request.getContextPath();
            cookie.setPath(contextPath == null || contextPath.isEmpty() ? "/" : contextPath);
            cookie.setMaxAge(365 * 24 * 3600);
            cookie.setHttpOnly(true);
            cookie.setSecure(request.isSecure());
            response.addCookie(cookie);
        }
    }

    private String resolveLang(HttpServletRequest request)
    {
        String paramLang = request.getParameter("lang");
        if (i18nProperties.isSupported(paramLang))
        {
            String lang = paramLang.toLowerCase(Locale.ROOT);
            request.getSession().setAttribute(ADMIN_LANG_SESSION_ATTR, lang);
            return lang;
        }
        try
        {
            Object sessionLang = request.getSession().getAttribute(ADMIN_LANG_SESSION_ATTR);
            if (sessionLang instanceof String && i18nProperties.isSupported(sessionLang.toString()))
            {
                return sessionLang.toString().toLowerCase(Locale.ROOT);
            }
            Object sessionLocale = request.getSession().getAttribute(SessionLocaleResolver.LOCALE_SESSION_ATTRIBUTE_NAME);
            if (sessionLocale instanceof Locale)
            {
                String lang = i18nProperties.langOf((Locale) sessionLocale);
                if (i18nProperties.isSupported(lang))
                {
                    return lang;
                }
            }
        }
        catch (RuntimeException ignored)
        {
            // 登录时 Shiro 会更换 Session ID，旧 Session 失效时降级到 Cookie/自动识别
        }
        String cookieLang = readLangCookie(request);
        if (cookieLang != null)
        {
            return cookieLang;
        }
        return localeDetectionService.detect(request);
    }

    private String readLangCookie(HttpServletRequest request)
    {
        Cookie[] cookies = request.getCookies();
        if (cookies == null)
        {
            return null;
        }
        for (Cookie cookie : cookies)
        {
            if (LANG_COOKIE.equals(cookie.getName()) && i18nProperties.isSupported(cookie.getValue()))
            {
                return cookie.getValue().toLowerCase(Locale.ROOT);
            }
        }
        return null;
    }
}
