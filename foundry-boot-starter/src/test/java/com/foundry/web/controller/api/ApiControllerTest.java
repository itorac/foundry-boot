package com.foundry.web.controller.api;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.apache.shiro.authz.AuthorizationException;
import org.apache.shiro.session.Session;
import org.apache.shiro.subject.Subject;
import org.apache.shiro.util.ThreadContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import com.foundry.common.constant.ShiroConstants;
import com.foundry.common.core.domain.entity.SysDictData;
import com.foundry.common.core.domain.entity.SysMenu;
import com.foundry.common.core.domain.entity.SysUser;
import com.foundry.common.exception.ServiceException;
import com.foundry.common.utils.MessageUtils;
import com.foundry.framework.shiro.web.filter.ApiAuthFilter;
import com.foundry.framework.shiro.web.filter.csrf.CsrfValidateFilter;
import com.foundry.framework.web.service.DictService;
import com.foundry.framework.web.service.I18nHelper;
import com.foundry.system.service.ISysConfigService;
import com.foundry.system.service.ISysMenuService;
import com.foundry.system.service.ISysRoleService;
import com.foundry.web.controller.api.system.ApiAuthController;
import com.foundry.web.controller.api.system.ApiDictController;
import com.foundry.web.controller.api.system.ApiMenuController;

/**
 * /manage/api/** 前端分离接口与 401/403/CSRF/Shiro 鉴权过滤器响应形态测试。
 */
class ApiControllerTest
{
    private ISysConfigService configService;

    private ISysMenuService menuService;

    private ISysRoleService roleService;

    private DictService dictService;

    private I18nHelper i18nHelper;

    private Session session;

    private MockMvc mockMvc;

    private SysUser user;

    @BeforeAll
    static void initMessageSource()
    {
        // 纯单元测试无 Spring 容器：AjaxResult.success 内部依赖 MessageUtils，这里提供一个最小 MessageSource 桩
        MessageUtils.setMessageSource(new MessageSource()
        {
            @Override
            public String getMessage(String code, Object[] args, String defaultMessage, Locale locale)
            {
                return code;
            }

            @Override
            public String getMessage(String code, Object[] args, Locale locale)
            {
                return code;
            }

            @Override
            public String getMessage(MessageSourceResolvable resolvable, Locale locale)
            {
                return resolvable.getCodes() == null ? "" : resolvable.getCodes()[0];
            }
        });
    }

    @BeforeEach
    void setUp()
    {
        configService = mock(ISysConfigService.class);
        menuService = mock(ISysMenuService.class);
        roleService = mock(ISysRoleService.class);
        dictService = mock(DictService.class);
        i18nHelper = mock(I18nHelper.class);
        session = mock(Session.class);

        when(i18nHelper.lang()).thenReturn("zh");
        when(configService.selectConfigByKey("sys.index.title")).thenReturn("测试管理后台");
        when(configService.selectConfigByKey("sys.index.footer")).thenReturn("true");
        when(configService.selectConfigByKey("sys.index.tagsView")).thenReturn("false");
        when(configService.selectConfigByKey("sys.index.menuStyle")).thenReturn("topnav");
        when(configService.selectConfigByKey("sys.account.initPasswordModify")).thenReturn("0");
        when(configService.selectConfigByKey("sys.account.passwordValidateDays")).thenReturn("0");

        user = new SysUser();
        user.setUserId(2L);
        user.setLoginName("tester");
        user.setUserName("测试员");
        when(roleService.selectRoleKeys(2L)).thenReturn(Set.of("common"));
        when(menuService.selectPermsByUserId(2L)).thenReturn(Set.of("system:user:list"));

        Subject subject = mock(Subject.class);
        when(subject.getPrincipal()).thenReturn(user);
        when(subject.getSession()).thenReturn(session);
        ThreadContext.bind(subject);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new ApiAuthController(configService, menuService, roleService, i18nHelper),
                        new ApiMenuController(menuService), new ApiDictController(dictService))
                .setControllerAdvice(new ApiExceptionAdvice())
                .build();
    }

    @AfterEach
    void tearDown()
    {
        ThreadContext.unbindSubject();
    }

    @Test
    void authInfoReturnsUserPermissionsAndConfig() throws Exception
    {
        mockMvc.perform(get("/manage/api/auth/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.user.userId").value(2))
                .andExpect(jsonPath("$.data.user.loginName").value("tester"))
                .andExpect(jsonPath("$.data.permissions[0]").value("system:user:list"))
                .andExpect(jsonPath("$.data.roles[0]").value("common"))
                .andExpect(jsonPath("$.data.admin").value(false))
                .andExpect(jsonPath("$.data.config.title").value("测试管理后台"))
                .andExpect(jsonPath("$.data.config.tagsView").value(false))
                .andExpect(jsonPath("$.data.lang").value("zh"))
                .andExpect(jsonPath("$.data.lockscreen").value(false));
    }

    @Test
    void csrfCreatesTokenInShiroSession() throws Exception
    {
        mockMvc.perform(get("/manage/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.token").value(notNullValue()))
                .andExpect(jsonPath("$.data.header").value(ShiroConstants.X_CSRF_TOKEN));

        verify(session).setAttribute(eq(ShiroConstants.CSRF_TOKEN), anyString());
    }

    @Test
    void menuRoutersReturnsTree() throws Exception
    {
        SysMenu menu = new SysMenu();
        menu.setMenuId(100L);
        menu.setMenuName("用户管理");
        menu.setUrl("/manage/system/user");
        when(menuService.selectMenusByUser(any(SysUser.class))).thenReturn(List.of(menu));

        mockMvc.perform(get("/manage/api/menu/routers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].menuName").value("用户管理"))
                .andExpect(jsonPath("$.data[0].url").value("/manage/system/user"));
    }

    @Test
    void dictReturnsListAndBatchMap() throws Exception
    {
        SysDictData dict = new SysDictData();
        dict.setDictLabel("正常");
        dict.setDictValue("0");
        when(dictService.getType("sys_normal_disable")).thenReturn(List.of(dict));

        mockMvc.perform(get("/manage/api/dict/sys_normal_disable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].dictLabel").value("正常"));

        mockMvc.perform(get("/manage/api/dict/batch").param("types", "sys_normal_disable,unknown"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sys_normal_disable[0].dictValue").value("0"))
                .andExpect(jsonPath("$.data.unknown").isArray());
    }

    @Test
    void apiAdviceReturns403And500Json() throws Exception
    {
        MockMvc apiMockMvc = MockMvcBuilders.standaloneSetup(new ThrowingController())
                .setControllerAdvice(new ApiExceptionAdvice())
                .build();

        apiMockMvc.perform(get("/boom/denied"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));

        apiMockMvc.perform(get("/boom/biz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("业务校验失败"));

        apiMockMvc.perform(get("/boom/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void apiAuthFilterReturns401JsonInsteadOfRedirect() throws Exception
    {
        TestApiAuthFilter filter = new TestApiAuthFilter();
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/manage/api/auth/info");
        MockHttpServletResponse res = new MockHttpServletResponse();

        assertFalse(filter.deny(req, res));
        assertEquals(401, res.getStatus());
        assertTrue(res.getContentAsString().contains("\"code\":401"));
    }

    @Test
    void csrfFilterReturns403JsonForApiPath() throws Exception
    {
        TestCsrfFilter filter = new TestCsrfFilter();
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/manage/api/system/user/remove");
        req.setServletPath("/manage/api/system/user/remove");
        MockHttpServletResponse res = new MockHttpServletResponse();

        assertFalse(filter.deny(req, res));
        assertEquals(403, res.getStatus());
        assertTrue(res.getContentAsString().contains("\"code\":403"));
    }

    @RestController
    static class ThrowingController
    {
        @GetMapping("/boom/denied")
        public Object denied()
        {
            throw new AuthorizationException("denied");
        }

        @GetMapping("/boom/biz")
        public Object biz()
        {
            throw new ServiceException("业务校验失败");
        }

        @GetMapping("/boom/unexpected")
        public Object unexpected()
        {
            throw new IllegalStateException("boom");
        }
    }

    static class TestApiAuthFilter extends ApiAuthFilter
    {
        boolean deny(ServletRequest request, ServletResponse response) throws Exception
        {
            return onAccessDenied(request, response);
        }
    }

    static class TestCsrfFilter extends CsrfValidateFilter
    {
        boolean deny(ServletRequest request, ServletResponse response) throws Exception
        {
            return onAccessDenied(request, response);
        }
    }
}
