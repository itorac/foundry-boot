package com.foundry.web.controller.api.system;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.entity.SysDictData;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.web.service.DictService;
import lombok.RequiredArgsConstructor;

/**
 * 前端分离（Vue）字典数据接口。
 *
 * <p>复用旧后台模板的字典来源 {@link DictService#getType(String)}（带缓存），
 * 替代模板中的 {@code @dict.getType('...')} 服务端注入。</p>
 *
 * @author itorac
 */
@RestController
@RequestMapping("/manage/api/dict")
@RequiredArgsConstructor
public class ApiDictController
{
    private final DictService dictService;

    /**
     * 单个字典类型的数据列表。
     *
     * @param dictType 字典类型（如 sys_normal_disable）
     */
    @GetMapping("/{dictType}")
    public AjaxResult dictType(@PathVariable("dictType") String dictType)
    {
        return AjaxResult.success(load(dictType));
    }

    /**
     * 批量获取多个字典类型的数据（逗号分隔），减少前端请求次数。
     *
     * @param types 字典类型，多个以英文逗号分隔（如 sys_normal_disable,sys_yes_no）
     */
    @GetMapping("/batch")
    public AjaxResult batch(@RequestParam("types") String types)
    {
        Map<String, List<SysDictData>> result = new LinkedHashMap<>();
        for (String dictType : StringUtils.str2List(types, ","))
        {
            result.put(dictType, load(dictType));
        }
        return AjaxResult.success(result);
    }

    private List<SysDictData> load(String dictType)
    {
        List<SysDictData> data = dictService.getType(dictType);
        return data == null ? Collections.emptyList() : data;
    }
}
