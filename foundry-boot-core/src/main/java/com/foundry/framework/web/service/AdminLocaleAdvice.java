package com.foundry.framework.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * 后台界面语言模型属性（供模板设置当前语言与加载英文翻译脚本）
 *
 * @author itorac
 */
@ControllerAdvice
public class AdminLocaleAdvice
{
    @Autowired
    private I18nHelper i18nHelper;

    @Autowired
    private JsI18nDictionary jsI18nDictionary;

    @ModelAttribute
    public void adminLocale(ModelMap mmap)
    {
        String lang = i18nHelper.lang();
        mmap.put("adminLang", lang);
        mmap.put("adminLocaleTag", i18nHelper.tag());
        mmap.put("localeOptions", i18nHelper.locales());
        mmap.put("adminLangLabel", i18nHelper.current().getLabel());
        mmap.put("i18nDict", jsI18nDictionary.dictionary(lang));
    }
}
