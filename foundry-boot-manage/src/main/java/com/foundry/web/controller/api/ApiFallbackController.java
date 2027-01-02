package com.foundry.web.controller.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.foundry.common.core.domain.AjaxResult;

/**
 * /manage/api/** 未匹配路径兜底，统一返回 404 JSON。
 *
 * <p>Spring MVC 的静态资源处理器抛出的 NoResourceFoundException 不经过
 * {@link ApiExceptionAdvice}（该 advice 只作用于本包控制器），因此用一个低优先级的
 * 通配映射兜底，保证未知 API 路径不会落到旧后台的 HTML 错误页。具体路径映射
 * （如 /manage/api/auth/info）优先级高于本兜底映射。</p>
 *
 * @author itorac
 */
@RestController
public class ApiFallbackController
{
    @RequestMapping("/manage/api/**")
    public ResponseEntity<AjaxResult> notFound()
    {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(AjaxResult.error(HttpStatus.NOT_FOUND.value(), "请求的接口不存在"));
    }
}
