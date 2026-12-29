package com.foundry.web.controller.system;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import com.foundry.common.core.controller.BaseController;
import com.foundry.common.core.domain.AjaxResult;
import com.foundry.common.core.domain.model.RegisterBody;
import com.foundry.common.utils.StringUtils;
import com.foundry.framework.shiro.service.SysRegisterService;
import com.foundry.framework.web.service.I18nHelper;
import com.foundry.framework.web.service.LoginPageService;
import com.foundry.system.service.ISysConfigService;
import org.springframework.ui.ModelMap;

/**
 * 注册验证
 * 
 * @author itorac
 */
@Slf4j
@Controller
@RequestMapping("/manage")
public class SysRegisterController extends BaseController
{
    @Autowired
    private SysRegisterService registerService;

    @Autowired
    private ISysConfigService configService;

    @Autowired
    private LoginPageService loginPageService;

    @Autowired
    private I18nHelper i18nHelper;

    /**
     * 注册
     *
     * <p>请求方式：HTTP　路径：/register</p>
     * @param mmap 请求参数
     * @return 视图名称
     */
    @GetMapping("/register")
    public String register(ModelMap mmap)
    {
        String lang = i18nHelper.lang();
        mmap.put("loginTitle", loginPageService.title(lang));
        mmap.put("loginBrand", loginPageService.brand(lang));
        mmap.put("loginWelcome", loginPageService.welcome(lang));
        mmap.put("loginSlogan", loginPageService.slogan(lang));
        mmap.put("loginCapabilities", loginPageService.capabilities(lang));
        return "register";
    }

    /**
     * ajaxRegister
     *
     * <p>请求方式：HTTP　路径：/register</p>
     * @param registerBody 请求参数
     * @return AjaxResult
     */
    @PostMapping("/register")
    @ResponseBody
    public AjaxResult ajaxRegister(RegisterBody registerBody)
    {
        if (!("true".equals(configService.selectConfigByKey("sys.account.registerUser"))))
        {
            return error("当前系统没有开启注册功能！");
        }
        String msg = registerService.register(registerBody);
        return StringUtils.isEmpty(msg) ? success() : error(msg);
    }
}
