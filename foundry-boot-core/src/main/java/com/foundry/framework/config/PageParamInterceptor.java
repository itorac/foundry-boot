package com.foundry.framework.config;

import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.ibatis.cache.CacheKey;
import org.apache.ibatis.executor.Executor;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.ResultHandler;
import org.apache.ibatis.session.RowBounds;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.foundry.common.utils.PageUtils;

/**
 * 分页参数注入插件：把 {@link PageUtils} 线程上下文中的 MP {@link IPage}
 * 注入当前查询参数，使官方 {@code PaginationInnerInterceptor} 能识别分页与排序，
 * 存量 Mapper XML 与 Service/Controller 签名保持不变。
 */
@Intercepts({
    @Signature(type = Executor.class, method = "query",
        args = { MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class }),
    @Signature(type = Executor.class, method = "query",
        args = { MappedStatement.class, Object.class, RowBounds.class, ResultHandler.class, CacheKey.class, BoundSql.class })
})
public class PageParamInterceptor implements Interceptor
{
    private static final String PAGE_KEY = "__mp_page";

    @Override
    public Object intercept(Invocation invocation) throws Throwable
    {
        Object[] args = invocation.getArgs();
        IPage<?> page = PageUtils.getPage();
        if (page == null || containsPage(args[1]))
        {
            return invocation.proceed();
        }
        args[1] = wrapParameter(args[1], page, ((MappedStatement) args[0]).getConfiguration());
        return invocation.proceed();
    }

    private boolean containsPage(Object parameter)
    {
        if (parameter instanceof IPage)
        {
            return true;
        }
        if (parameter instanceof Map)
        {
            for (Object value : ((Map<?, ?>) parameter).values())
            {
                if (value instanceof IPage)
                {
                    return true;
                }
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    private Object wrapParameter(Object parameter, IPage<?> page, Configuration configuration)
    {
        if (parameter instanceof Map)
        {
            Map<Object, Object> copy = new LinkedHashMap<>((Map<Object, Object>) parameter);
            copy.put(PAGE_KEY, page);
            return copy;
        }
        return new EntityPageParamMap(parameter, page, configuration);
    }

    /**
     * 兼容器件：既承载分页对象，又按实体属性回退解析 XML 中的参数表达式
     */
    public static class EntityPageParamMap extends LinkedHashMap<String, Object>
    {
        private static final long serialVersionUID = 1L;

        private final transient Object entity;

        private final transient MetaObject metaObject;

        EntityPageParamMap(Object entity, IPage<?> page, Configuration configuration)
        {
            super.put(PAGE_KEY, page);
            this.entity = entity;
            this.metaObject = entity == null ? null : configuration.newMetaObject(entity);
        }

        public Object getEntity()
        {
            return entity;
        }

        @Override
        public boolean containsKey(Object key)
        {
            return super.containsKey(key) || (metaObject != null && metaObject.hasGetter(String.valueOf(key)));
        }

        @Override
        public Object get(Object key)
        {
            if (super.containsKey(key))
            {
                return super.get(key);
            }
            if (metaObject != null && metaObject.hasGetter(String.valueOf(key)))
            {
                return metaObject.getValue(String.valueOf(key));
            }
            return null;
        }

        @Override
        public Object getOrDefault(Object key, Object defaultValue)
        {
            Object value = get(key);
            return value != null ? value : super.getOrDefault(key, defaultValue);
        }
    }
}
