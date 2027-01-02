package com.foundry.framework.config;

import static org.junit.jupiter.api.Assertions.*;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import org.junit.jupiter.api.Test;

class I18nResourceConsistencyTest
{
    @Test
    void propertiesShouldHaveNoDuplicateKeysAndMatchBetweenLocales() throws Exception
    {
        Map<String, String> zh = load("/i18n/messages.properties");
        Map<String, String> en = load("/i18n/messages_en.properties");
        assertEquals(zh.keySet(), en.keySet(), "中英文 i18n key 集合必须完全一致");
        assertFalse(zh.isEmpty());
        assertTrue(zh.containsKey("error.not.found"));
    }

    private Map<String, String> load(String resource) throws Exception
    {
        Map<String, String> map = new HashMap<>();
        Set<String> seen = new HashSet<>();
        try (InputStream in = getClass().getResourceAsStream(resource);
             BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)))
        {
            assertNotNull(in, "找不到资源: " + resource);
            String line;
            while ((line = reader.readLine()) != null)
            {
                String trimmed = line.stripLeading();
                if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("!"))
                {
                    continue;
                }
                int idx = trimmed.indexOf('=');
                if (idx <= 0)
                {
                    continue;
                }
                String key = trimmed.substring(0, idx).trim();
                assertFalse(seen.contains(key), resource + " 存在重复 key: " + key);
                seen.add(key);
                map.put(key, trimmed.substring(idx + 1));
            }
        }
        return map;
    }
}
