package com.foundry.web.controller.api;

import jakarta.validation.ConstraintViolationException;
import org.apache.shiro.authz.AuthorizationException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.exception.ServiceException;
import com.foundry.common.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;

/**
 * /manage/api/**（前端分离接口）专用异常处理。
 *
 * <p>仅作用于 {@code com.foundry.web.controller.api} 包，优先级高于原有
 * {@code GlobalExceptionHandler}；旧后台页面与旧 JSON 接口的错误返回保持原样。</p>
 *
 * <p>约定：</p>
 * <ul>
 * <li>无权限（Shiro AuthorizationException）→ HTTP 403 + {@code {"code":403,"msg":"..."}}</li>
 * <li>参数校验失败 → HTTP 400 + {@code {"code":400,"msg":"..."}}</li>
 * <li>业务异常（ServiceException）→ HTTP 200 + {@code {"code":500,"msg":"..."}}（沿用旧接口约定）</li>
 * <li>未知异常 → HTTP 500 + 通用提示，不返回堆栈</li>
 * </ul>
 *
 * @author itorac
 */
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "com.foundry.web.controller.api")
public class ApiExceptionAdvice
{
    /** 无权限 */
    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<AjaxResult> handleAuthorizationException(AuthorizationException e)
    {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(AjaxResult.error(HttpStatus.FORBIDDEN.value(), "没有权限访问该资源"));
    }

    /** 表单/JSON 对象绑定校验失败（含 MethodArgumentNotValidException） */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<AjaxResult> handleBindException(BindException e)
    {
        String message = e.getBindingResult() != null ? firstFieldMessage(e.getFieldError()) : e.getMessage();
        return badRequest(message);
    }

    /** 路径/查询参数约束校验失败 */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<AjaxResult> handleConstraintViolation(ConstraintViolationException e)
    {
        String message = e.getConstraintViolations() == null ? null : e.getConstraintViolations().stream()
                .findFirst().map(v -> v.getMessage()).orElse(null);
        return badRequest(message);
    }

    /** 缺少必填参数或参数类型不匹配 */
    @ExceptionHandler({ MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class })
    public ResponseEntity<AjaxResult> handleBadRequest(Exception e)
    {
        return badRequest(e.getMessage());
    }

    /** 业务异常：沿用旧接口的 HTTP 200 + code 500 约定 */
    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleServiceException(ServiceException e)
    {
        return AjaxResult.error(e.getMessage());
    }

    /** 接口不存在 */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<AjaxResult> handleNoResourceFound(NoResourceFoundException e)
    {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(AjaxResult.error(HttpStatus.NOT_FOUND.value(), "请求的接口不存在"));
    }

    /** 兜底：记录完整堆栈，仅返回通用提示 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<AjaxResult> handleException(Exception e)
    {
        log.error("API 请求处理失败", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(AjaxResult.error(HttpStatus.INTERNAL_SERVER_ERROR.value(), "系统繁忙，请稍后再试"));
    }

    private ResponseEntity<AjaxResult> badRequest(String message)
    {
        String msg = StringUtils.isEmpty(message) ? "请求参数不合法" : message;
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(AjaxResult.error(HttpStatus.BAD_REQUEST.value(), msg));
    }

    private String firstFieldMessage(FieldError fieldError)
    {
        return fieldError == null ? null : fieldError.getDefaultMessage();
    }
}
