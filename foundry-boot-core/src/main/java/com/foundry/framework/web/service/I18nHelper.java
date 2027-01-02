package com.foundry.framework.web.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import com.foundry.framework.config.I18nProperties;
import com.foundry.framework.config.I18nProperties.LocaleOption;

/**
 * 后台多语言辅助工具（模板中用 @i18n 调用）
 */
@Component("i18n")
public class I18nHelper
{
    @Autowired
    private I18nProperties i18nProperties;

    /** 当前语言编码 */
    public String lang()
    {
        return i18nProperties.langOf(LocaleContextHolder.getLocale());
    }

    /** 当前语言 BCP 47 标签（html lang） */
    public String tag()
    {
        LocaleOption option = current();
        return option.getTag() == null ? i18nProperties.getDefaultOption().getTag() : option.getTag();
    }

    /** 支持的语言列表（语言切换器循环用） */
    public List<LocaleOption> locales()
    {
        return i18nProperties.getLocales();
    }

    /** 当前语言配置 */
    public LocaleOption current()
    {
        LocaleOption option = i18nProperties.getOption(lang());
        return option == null ? i18nProperties.getDefaultOption() : option;
    }
}
