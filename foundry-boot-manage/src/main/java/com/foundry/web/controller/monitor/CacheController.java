package com.foundry.web.controller.monitor;

import lombok.extern.slf4j.Slf4j;

import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.framework.web.service.CacheService;

/**
 * 缓存监控
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage/monitor/cache")
public class CacheController extends BaseController
{
    private String prefix = "monitor/cache";

    @Autowired
    private CacheService cacheService;

    /**
     * cache
     *
     * <p>请求方式：HTTP</p>
     * <p>权限标识：monitor:cache:view</p>
     * @param mmap 请求参数
     * @return 视图名称
     */
    @RequiresPermissions("monitor:cache:view")
    @GetMapping()
    public String cache(ModelMap mmap)
    {
        mmap.put("cacheNames", cacheService.getCacheNames());
        return prefix + "/cache";
    }

    /**
     * 获取CacheNames
     *
     * <p>请求方式：HTTP　路径：/getNames</p>
     * <p>权限标识：monitor:cache:view</p>
     * @param mmap 请求参数
     * @return 视图名称
     */
    @RequiresPermissions("monitor:cache:view")
    @PostMapping("/getNames")
    public String getCacheNames(ModelMap mmap)
    {
        mmap.put("cacheNames", cacheService.getCacheNames());
        return prefix + "/cache::fragment-cache-names";
    }

    /**
     * 获取CacheKeys
     *
     * <p>请求方式：HTTP　路径：/getKeys</p>
     * <p>权限标识：monitor:cache:view</p>
     * @param cacheName 请求参数
     * @param mmap 请求参数
     * @return 视图名称
     */
    @RequiresPermissions("monitor:cache:view")
    @PostMapping("/getKeys")
    public String getCacheKeys(String cacheName, ModelMap mmap)
    {
        mmap.put("cacheName", cacheName);
        mmap.put("cacheKeys", cacheService.getCacheKeys(cacheName));
        return prefix + "/cache::fragment-cache-kyes";
    }

    /**
     * 获取CacheValue
     *
     * <p>请求方式：HTTP　路径：/getValue</p>
     * <p>权限标识：monitor:cache:view</p>
     * @param cacheName 请求参数
     * @param cacheKey 请求参数
     * @param mmap 请求参数
     * @return 视图名称
     */
    @RequiresPermissions("monitor:cache:view")
    @PostMapping("/getValue")
    public String getCacheValue(String cacheName, String cacheKey, ModelMap mmap)
    {
        mmap.put("cacheName", cacheName);
        mmap.put("cacheKey", cacheKey);
        mmap.put("cacheValue", cacheService.getCacheValue(cacheName, cacheKey));
        return prefix + "/cache::fragment-cache-value";
    }

    /**
     * clearCacheName
     *
     * <p>请求方式：HTTP　路径：/clearCacheName</p>
     * <p>权限标识：monitor:cache:view</p>
     * @param cacheName 请求参数
     * @param mmap 请求参数
     * @return AjaxResult
     */
    @RequiresPermissions("monitor:cache:view")
    @PostMapping("/clearCacheName")
    @ResponseBody
    public AjaxResult clearCacheName(String cacheName, ModelMap mmap)
    {
        cacheService.clearCacheName(cacheName);
        return AjaxResult.success();
    }

    /**
     * clearCacheKey
     *
     * <p>请求方式：HTTP　路径：/clearCacheKey</p>
     * <p>权限标识：monitor:cache:view</p>
     * @param cacheName 请求参数
     * @param cacheKey 请求参数
     * @param mmap 请求参数
     * @return AjaxResult
     */
    @RequiresPermissions("monitor:cache:view")
    @PostMapping("/clearCacheKey")
    @ResponseBody
    public AjaxResult clearCacheKey(String cacheName, String cacheKey, ModelMap mmap)
    {
        cacheService.clearCacheKey(cacheName, cacheKey);
        return AjaxResult.success();
    }

    /**
     * clearAll
     *
     * <p>请求方式：HTTP　路径：/clearAll</p>
     * <p>权限标识：monitor:cache:view</p>
     * @param mmap 请求参数
     * @return AjaxResult
     */
    @RequiresPermissions("monitor:cache:view")
    @GetMapping("/clearAll")
    @ResponseBody
    public AjaxResult clearAll(ModelMap mmap)
    {
        cacheService.clearAll();
        return AjaxResult.success();
    }
}
