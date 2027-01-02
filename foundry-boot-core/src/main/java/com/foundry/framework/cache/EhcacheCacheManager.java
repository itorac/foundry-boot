package com.foundry.framework.cache;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.sf.ehcache.Element;
import org.apache.shiro.cache.Cache;
import org.apache.shiro.cache.CacheException;
import org.apache.shiro.cache.CacheManager;

/**
 * Ehcache 到 Shiro 3 CacheManager 接口的桥接适配器。
 * 替代 Shiro 3 已移除的 shiro-ehcache 模块，保留原有 ehcache-shiro.xml 缓存名称与 TTL 策略。
 */
public class EhcacheCacheManager implements CacheManager
{
    private final net.sf.ehcache.CacheManager nativeCacheManager;

    public EhcacheCacheManager(net.sf.ehcache.CacheManager nativeCacheManager)
    {
        this.nativeCacheManager = nativeCacheManager;
    }

    public net.sf.ehcache.CacheManager getNativeCacheManager()
    {
        return nativeCacheManager;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <K, V> Cache<K, V> getCache(String name) throws CacheException
    {
        try
        {
            net.sf.ehcache.Ehcache ehcache = nativeCacheManager.getCache(name);
            if (ehcache == null)
            {
                nativeCacheManager.addCacheIfAbsent(name);
                ehcache = nativeCacheManager.getCache(name);
            }
            return new EhcacheBridge<>(ehcache);
        }
        catch (Exception e)
        {
            throw new CacheException("Unable to get cache named [" + name + "]", e);
        }
    }

    /**
     * Ehcache Element 与 Shiro Cache KV 语义的轻量包装
     */
    private static final class EhcacheBridge<K, V> implements Cache<K, V>
    {
        private final net.sf.ehcache.Ehcache ehcache;

        EhcacheBridge(net.sf.ehcache.Ehcache ehcache)
        {
            this.ehcache = ehcache;
        }

        @Override
        @SuppressWarnings("unchecked")
        public V get(K key) throws CacheException
        {
            if (key == null)
            {
                return null;
            }
            Element element = ehcache.get(key);
            return element == null ? null : (V) element.getObjectValue();
        }

        @Override
        public V put(K key, V value) throws CacheException
        {
            V previous = get(key);
            ehcache.put(new Element(key, value));
            return previous;
        }

        @Override
        public V remove(K key) throws CacheException
        {
            V previous = get(key);
            ehcache.remove(key);
            return previous;
        }

        @Override
        public void clear() throws CacheException
        {
            ehcache.removeAll();
        }

        @Override
        public int size()
        {
            return ehcache.getSize();
        }

        @Override
        @SuppressWarnings("unchecked")
        public Set<K> keys()
        {
            return new HashSet<>((Collection<K>) ehcache.getKeys());
        }

        @Override
        public Collection<V> values()
        {
            Collection<V> values = new ArrayList<>();
            for (K key : keys())
            {
                V val = get(key);
                if (val != null)
                {
                    values.add(val);
                }
            }
            return values;
        }
    }
}
