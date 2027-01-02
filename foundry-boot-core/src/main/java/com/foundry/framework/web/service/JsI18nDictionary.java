package com.foundry.framework.web.service;

import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import com.foundry.framework.config.I18nProperties;

/**
 * 服务端生成 JS 文案词典（中文原文 -> 当前语言译文）
 * <p>仅供模板内联脚本中的动态提示与表格列标题使用，避免 DOM 文本打补丁。</p>
 */
@Component
public class JsI18nDictionary
{
    private final I18nProperties i18nProperties;

    private final Map<String, Map<String, String>> cache = new ConcurrentHashMap<>();

    public JsI18nDictionary(I18nProperties i18nProperties)
    {
        this.i18nProperties = i18nProperties;
    }

    public Map<String, String> dictionary(String lang)
    {
        if (lang == null || i18nProperties.isDefault(lang))
        {
            return Collections.emptyMap();
        }
        return cache.computeIfAbsent(lang, this::load);
    }

    private Map<String, String> load(String lang)
    {
        Properties base = read("i18n/messages.properties");
        Properties target = read("i18n/messages_" + lang + ".properties");
        Map<String, String> dict = new LinkedHashMap<>();
        for (String key : base.stringPropertyNames())
        {
            if (!key.startsWith("ui.") && !key.startsWith("msg.") && !key.startsWith("js."))
            {
                continue;
            }
            String zh = base.getProperty(key);
            String translated = target.getProperty(key, zh);
            if (zh != null && !zh.equals(translated))
            {
                dict.put(zh, translated);
            }
        }
        return dict;
    }

    private Properties read(String location)
    {
        Properties props = new Properties();
        ClassPathResource resource = new ClassPathResource(location);
        if (!resource.exists())
        {
            return props;
        }
        try (InputStreamReader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))
        {
            props.load(reader);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Failed to load i18n resource: " + location, e);
        }
        return props;
    }
}
