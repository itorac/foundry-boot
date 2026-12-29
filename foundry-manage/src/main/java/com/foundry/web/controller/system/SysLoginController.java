package com.foundry.web.controller.system;

import lombok.extern.slf4j.Slf4j;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.model.LoginBody;
import com.foundry.common.core.text.Convert;
import com.foundry.common.utils.MessageUtils;
import com.foundry.common.utils.ServletUtils;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.web.service.ConfigService;
import com.foundry.framework.web.service.I18nHelper;
import com.foundry.framework.web.service.LoginPageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 登录验证
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage")
public class SysLoginController extends BaseController
{
    /**
     * 是否开启记住我功能
      *
      * <p>请求方式：HTTP　路径：/login</p>
      * @param request 请求参数
      * @param response 请求参数
      * @param mmap 请求参数
      * @return 视图名称
     */
    @Value("${shiro.rememberMe.enabled: false}")
    private boolean rememberMe;

    @Autowired
    private ConfigService configService;

    @Autowired
    private LoginPageService loginPageService;

    @Autowired
    private I18nHelper i18nHelper;

    /**
     * 登录
     *
     * <p>请求方式：HTTP　路径：/login</p>
     * @param request 请求参数
     * @param response 请求参数
     * @param mmap 请求参数
     * @return 视图名称
     */
    @GetMapping("/login")
    public String login(HttpServletRequest request, HttpServletResponse response, ModelMap mmap)
    {
        // 如果是Ajax请求，返回Json字符串。
        if (ServletUtils.isAjaxRequest(request))
        {
            return ServletUtils.renderString(response, "{\"code\":\"1\",\"msg\":\"未登录或登录超时。请重新登录\"}");
        }
        // 是否开启记住我
        mmap.put("isRemembered", rememberMe);
        // 是否开启用户注册
        mmap.put("isAllowRegister", Convert.toBool(configService.getKey("sys.account.registerUser"), false));
        // 登录页文案（后台「登录页配置」维护）
        String lang = i18nHelper.lang();
        mmap.put("loginTitle", loginPageService.title(lang));
        mmap.put("loginBrand", loginPageService.brand(lang));
        mmap.put("loginWelcome", loginPageService.welcome(lang));
        mmap.put("loginSlogan", loginPageService.slogan(lang));
        mmap.put("loginFormTitle", loginPageService.formTitle(lang));
        mmap.put("loginUsername", loginPageService.username(lang));
        mmap.put("loginPassword", loginPageService.password(lang));
        mmap.put("loginCaptcha", loginPageService.captcha(lang));
        mmap.put("loginRemember", loginPageService.remember(lang));
        mmap.put("loginButton", loginPageService.button(lang));
        mmap.put("loginCapabilities", loginPageService.capabilities(lang));
        return "login";
    }

    /**
     * ajaxLogin
     *
     * <p>请求方式：HTTP　路径：/login</p>
     * @param loginBody 请求参数
     * @return AjaxResult
     */
    @PostMapping("/login")
    @ResponseBody
    public AjaxResult ajaxLogin(LoginBody loginBody)
    {
        UsernamePasswordToken token = new UsernamePasswordToken(loginBody.getUsername(), loginBody.getPassword(), loginBody.getRememberMe());
        Subject subject = SecurityUtils.getSubject();
        try
        {
            subject.login(token);
            return success();
        }
        catch (AuthenticationException e)
        {
            String msg = MessageUtils.message("msg.auth.failed");
            if (StringUtils.isNotEmpty(e.getMessage()))
            {
                msg = e.getMessage();
            }
            return error(msg);
        }
    }

    /**
     * unauth
     *
     * <p>请求方式：HTTP　路径：/unauth</p>
     * @return 视图名称
     */
    @GetMapping("/unauth")
    public String unauth()
    {
        return "error/unauth";
    }
}
