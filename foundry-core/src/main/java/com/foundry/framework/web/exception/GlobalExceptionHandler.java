package com.foundry.framework.web.exception;

import lombok.extern.slf4j.Slf4j;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.shiro.authz.AuthorizationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.exception.ServiceException;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.security.PermissionUtils;

/**
 * 全局异常处理器
 * 
 * @author itorac
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler
{
    /** 默认不向客户端暴露未知异常详情，避免 SQL/类名/路径等敏感信息外泄 */
    @Value("${foundry.security.expose-exception-detail:false}")
    private boolean exposeExceptionDetail;

    /**
     * 权限校验异常（ajax请求返回json，redirect请求跳转页面）
     */
    @ExceptionHandler(AuthorizationException.class)
    public Object handleAuthorizationException(AuthorizationException e, HttpServletRequest request, HttpServletResponse response)
    {
        String requestURI = request.getRequestURI();
        response.setStatus(HttpStatus.FORBIDDEN.value());
        log.warn("请求地址'{}',权限校验失败'{}'", requestURI, e.getMessage());
        if (ServletUtils.isAjaxRequest(request))
        {
            return AjaxResult.error(HttpStatus.FORBIDDEN.value(), PermissionUtils.getMsg(e.getMessage()));
        }
        else
        {
            return new ModelAndView("error/unauth");
        }
    }

    /**
     * 统一错误响应：ajax 返回 JSON，页面请求返回错误页视图
     * <p>页面请求 Content-Type 为 text/html，直接返回 AjaxResult(Map) 会触发
     * Spring Boot 4 的 No converter for LinkedHashMap 二次异常并破坏会话。</p>
     */
    private Object errorResponse(HttpServletRequest request, HttpServletResponse response, int status, String message)
    {
        response.setStatus(status);
        if (ServletUtils.isAjaxRequest(request))
        {
            return AjaxResult.error(status, message);
        }
        return new ModelAndView("error/service", "errorMessage", message);
    }

    private Object errorResponse(HttpServletRequest request, String message)
    {
        return errorResponse(request, HttpStatus.INTERNAL_SERVER_ERROR.value(), message);
    }

    private Object errorResponse(HttpServletRequest request, int status, String message)
    {
        if (ServletUtils.isAjaxRequest(request))
        {
            return AjaxResult.error(status, message);
        }
        ModelAndView mv = new ModelAndView("error/service", "errorMessage", message);
        mv.setStatus(org.springframework.http.HttpStatus.valueOf(status));
        return mv;
    }

    /**
     * 静态资源/路径未找到（404）：返回真实 404 状态码，不记 ERROR 日志、不落入 500 兜底
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNoResourceFoundException(NoResourceFoundException e, HttpServletRequest request,
            HttpServletResponse response)
    {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        log.debug("请求地址'{}'不存在(404)", request.getRequestURI());
        if (ServletUtils.isAjaxRequest(request))
        {
            return AjaxResult.error(HttpStatus.NOT_FOUND.value(), MessageUtils.message("error.not.found"));
        }
        return new ModelAndView("error/404");
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Object handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e,
            HttpServletRequest request, HttpServletResponse response)
    {
        String requestURI = request.getRequestURI();
        log.warn("请求地址'{}',不支持'{}'请求", requestURI, e.getMethod());
        return errorResponse(request, response, HttpStatus.METHOD_NOT_ALLOWED.value(), e.getMessage());
    }

    /**
     * 响应状态异常（如不支持的语言前缀返回 404）
     */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<AjaxResult> handleResponseStatusException(ResponseStatusException e)
    {
        String msg = e.getReason() == null ? e.getMessage() : e.getReason();
        return ResponseEntity.status(e.getStatusCode()).body(AjaxResult.error(msg));
    }

    /**
     * 未知异常统一文案：详细堆栈仅写服务端日志
     */
    private String safeMessage(Exception e)
    {
        if (exposeExceptionDetail)
        {
            return e.getMessage();
        }
        return MessageUtils.message("error.system.busy");
    }

    /**
     * 拦截未知的运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public Object handleRuntimeException(RuntimeException e, HttpServletRequest request, HttpServletResponse response)
    {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生未知异常.", requestURI, e);
        return errorResponse(request, response, HttpStatus.INTERNAL_SERVER_ERROR.value(), safeMessage(e));
    }

    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public Object handleException(Exception e, HttpServletRequest request, HttpServletResponse response)
    {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生系统异常.", requestURI, e);
        return errorResponse(request, response, HttpStatus.INTERNAL_SERVER_ERROR.value(), safeMessage(e));
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public Object handleServiceException(ServiceException e, HttpServletRequest request)
    {
        log.warn("业务异常: {}", e.getMessage());
        if (ServletUtils.isAjaxRequest(request))
        {
            return AjaxResult.error(e.getMessage());
        }
        else
        {
            return new ModelAndView("error/service", "errorMessage", e.getMessage());
        }
    }

    /**
     * 数据库异常
     */
    @ExceptionHandler(DataAccessException.class)
    public Object handleDataAccessException(DataAccessException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.error("请求地址'{}',发生数据异常.", requestURI, e);
        return errorResponse(request, "数据处理失败，请联系管理员");
    }

    /**
     * 请求路径中缺少必需的路径变量
     */
    @ExceptionHandler(MissingPathVariableException.class)
    public Object handleMissingPathVariableException(MissingPathVariableException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.error("请求路径中缺少必需的路径变量'{}',发生系统异常.", requestURI, e);
        return errorResponse(request, String.format("请求路径中缺少必需的路径变量[%s]", e.getVariableName()));
    }

    /**
     * 请求参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Object handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request)
    {
        String requestURI = request.getRequestURI();
        log.error("请求参数类型不匹配'{}',发生系统异常.", requestURI, e);
        return errorResponse(request, String.format("请求参数类型不匹配，参数[%s]要求类型为：'%s'", e.getName(), e.getRequiredType().getName()));
    }

    /**
     * 自定义验证异常
     */
    @ExceptionHandler(BindException.class)
    public Object handleBindException(BindException e, HttpServletRequest request)
    {
        log.error(e.getMessage(), e);
        String message = e.getAllErrors().get(0).getDefaultMessage();
        return errorResponse(request, message);
    }

    /**
     * Bean 参数校验异常（@Validated 实体参数）
     */
    @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
    public Object handleMethodArgumentNotValid(org.springframework.web.bind.MethodArgumentNotValidException e,
            HttpServletRequest request)
    {
        log.error(e.getMessage(), e);
        String message = e.getBindingResult().getAllErrors().stream()
                .map(err -> err.getDefaultMessage())
                .findFirst()
                .orElse("参数校验失败");
        return errorResponse(request, message);
    }

    /**
     * 方法参数校验异常（@Validated 参数级校验）
     */
    @ExceptionHandler(jakarta.validation.ConstraintViolationException.class)
    public Object handleConstraintViolation(jakarta.validation.ConstraintViolationException e,
            HttpServletRequest request)
    {
        log.error(e.getMessage(), e);
        String message = e.getConstraintViolations().stream()
                .map(v -> v.getMessage())
                .findFirst()
                .orElse("参数校验失败");
        return errorResponse(request, message);
    }
}
