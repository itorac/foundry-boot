package com.foundry.common.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * 获取 i18n 资源文件（启动时由 Spring 注入 MessageSource，静态方法直接复用）
 *
 * @author itorac
 */
@Component
public class MessageUtils
{
    private static MessageSource messageSource;

    @Autowired
    public MessageUtils(MessageSource messageSource)
    {
        MessageUtils.messageSource = messageSource;
    }

    /**
     * 根据消息键和参数获取国际化文案
     */
    public static String message(String code, Object... args)
    {
        if (messageSource == null)
        {
            throw new IllegalStateException("MessageUtils 尚未由 Spring 容器初始化");
        }
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    /**
     * 供非 Spring 环境（如纯单元测试）显式设置 MessageSource
     */
    public static void setMessageSource(MessageSource source)
    {
        MessageUtils.messageSource = source;
    }
}
